package com.echogarden.config;

import com.echogarden.util.RequestUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;

/**
 * 简单的按 IP 限流：不同接口不同额度，防止注册、登录、验证码和评论被脚本刷爆。
 * 个人博客规模不需要引入 Redis，进程内固定窗口足够。
 *
 * <p>计数器有界：定期淘汰已过期窗口；仍超上限时只淘汰最久未活跃的条目，
 * 绝不整体清空（否则攻击者刷满计数器就能重置所有人的额度）。
 */
@Component
public class RateLimitConfig extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitConfig.class);
    private static final long WINDOW_MS = 60_000L;
    private static final int MAX_COUNTERS = 20_000;
    private static final long CLEANUP_INTERVAL_MS = 10_000L;

    private final List<Rule> rules = new ArrayList<>();
    private final ConcurrentHashMap<String, Counter> counters = new ConcurrentHashMap<>();
    private final AtomicLong lastCleanupAt = new AtomicLong(0);

    public RateLimitConfig() {
        rules.add(new Rule("chat", "POST /api/chat", 30, m -> m.equals("POST"), p -> p.startsWith("/api/chat")));
        rules.add(new Rule("captcha", "GET /api/auth/captcha", 20, m -> true, p -> p.equals("/api/auth/captcha")));
        rules.add(new Rule("register", "POST /api/auth/register", 10, m -> m.equals("POST"), p -> p.equals("/api/auth/register")));
        // 管理员登录单独严格限流：每 IP 每分钟 5 次，挡在线爆破
        rules.add(new Rule("admin-login", "POST /api/admin/login", 5, m -> m.equals("POST"), p -> p.equals("/api/admin/login")));
        rules.add(new Rule("login", "POST /api/auth/login", 20, m -> m.equals("POST"), p -> p.equals("/api/auth/login")));
        rules.add(new Rule("password", "修改密码", 10, m -> m.equals("PUT"), p -> p.equals("/api/auth/password") || p.equals("/api/admin/password")));
        rules.add(new Rule("comment", "发表评论", 12, m -> m.equals("POST"), p -> p.endsWith("/comments")));
        rules.add(new Rule("guestbook", "留言", 12, m -> m.equals("POST"), p -> p.equals("/api/guestbook")));
        rules.add(new Rule("like", "点赞", 90, m -> m.equals("POST"), p -> p.endsWith("/like")));
    }

    /** Strip matrix parameters (;foo=bar) and collapse repeated slashes so attackers cannot bypass rules. */
    public static String normalizePath(String rawUri) {
        if (rawUri == null || rawUri.isEmpty()) {
            return "/";
        }
        String withoutMatrix = rawUri.replaceAll(";[^/]*", "");
        String collapsed = withoutMatrix.replaceAll("/{2,}", "/");
        if (collapsed.length() > 1 && collapsed.endsWith("/")) {
            collapsed = collapsed.substring(0, collapsed.length() - 1);
        }
        return collapsed;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String method = request.getMethod();
        String path = normalizePath(request.getRequestURI());

        Rule matched = null;
        for (Rule rule : rules) {
            if (rule.method().test(method) && rule.path().test(path)) {
                matched = rule;
                break;
            }
        }

        if (matched == null || "OPTIONS".equalsIgnoreCase(method)) {
            filterChain.doFilter(request, response);
            return;
        }

        String ip = RequestUtils.clientIp(request);
        String key = matched.name() + "|" + ip;
        evictIfNeeded();
        Counter counter = counters.computeIfAbsent(key, k -> new Counter());
        int current = counter.increment();

        if (current > matched.limit()) {
            log.warn("Rate limit exceeded for {} on {} by {}", matched.label(), path, ip);
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("{\"error\":\"操作过于频繁，请稍后再试\",\"retryAfter\":60}");
            return;
        }

        response.setHeader("X-RateLimit-Limit", String.valueOf(matched.limit()));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(Math.max(0, matched.limit() - current)));
        filterChain.doFilter(request, response);
    }

    /**
     * 有界淘汰：先删窗口已过期的条目；若仍超过上限（大量不同 IP 同时活跃），
     * 只删最久未活跃的一批，保留正在被限流的活跃计数。
     */
    private void evictIfNeeded() {
        long now = System.currentTimeMillis();
        boolean overLimit = counters.size() > MAX_COUNTERS;
        long last = lastCleanupAt.get();
        // 常规清理 10 秒一次；超限时最多 1 秒一次，避免洪泛时反复全表扫描
        if (now - last < (overLimit ? 1_000L : CLEANUP_INTERVAL_MS)) {
            return;
        }
        if (!lastCleanupAt.compareAndSet(last, now)) {
            return;
        }
        counters.entrySet().removeIf(e -> e.getValue().isExpired(now));
        int excess = counters.size() - MAX_COUNTERS;
        if (excess > 0) {
            List<Map.Entry<String, Counter>> oldest = new ArrayList<>(counters.entrySet());
            oldest.sort(Comparator.comparingLong(e -> e.getValue().lastSeenAt()));
            int toRemove = Math.min(oldest.size(), excess + MAX_COUNTERS / 10);
            for (int i = 0; i < toRemove; i++) {
                counters.remove(oldest.get(i).getKey(), oldest.get(i).getValue());
            }
            log.warn("Rate limit counters over capacity, evicted {} oldest entries", toRemove);
        }
    }

    private record Rule(String name, String label, int limit, Predicate<String> method, Predicate<String> path) {
    }

    private static final class Counter {
        private int count;
        private long windowStart = System.currentTimeMillis();
        private volatile long lastSeen = windowStart;

        synchronized int increment() {
            long now = System.currentTimeMillis();
            if (now - windowStart > WINDOW_MS) {
                count = 0;
                windowStart = now;
            }
            lastSeen = now;
            count++;
            return count;
        }

        synchronized boolean isExpired(long now) {
            return now - windowStart > WINDOW_MS;
        }

        long lastSeenAt() {
            return lastSeen;
        }
    }
}
