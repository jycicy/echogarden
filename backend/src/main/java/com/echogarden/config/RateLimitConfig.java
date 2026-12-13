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
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * 简单的按 IP 限流：不同接口不同额度，防止注册、登录、验证码和评论被脚本刷爆。
 * 个人博客规模不需要引入 Redis，进程内滑动窗口足够。
 */
@Component
public class RateLimitConfig extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitConfig.class);
    private static final long WINDOW_MS = 60_000L;

    private final List<Rule> rules = new ArrayList<>();
    private final ConcurrentHashMap<String, Counter> counters = new ConcurrentHashMap<>();

    public RateLimitConfig() {
        rules.add(new Rule("chat", "POST /api/chat", 30, m -> m.equals("POST"), p -> p.startsWith("/api/chat")));
        rules.add(new Rule("captcha", "GET /api/auth/captcha", 20, m -> true, p -> p.equals("/api/auth/captcha")));
        rules.add(new Rule("register", "POST /api/auth/register", 10, m -> m.equals("POST"), p -> p.equals("/api/auth/register")));
        rules.add(new Rule("login", "POST /api/auth/login", 20, m -> m.equals("POST"), p -> p.equals("/api/auth/login")));
        rules.add(new Rule("comment", "发表评论", 12, m -> m.equals("POST"), p -> p.endsWith("/comments")));
        rules.add(new Rule("guestbook", "留言", 12, m -> m.equals("POST"), p -> p.equals("/api/guestbook")));
        rules.add(new Rule("like", "点赞", 90, m -> m.equals("POST"), p -> p.endsWith("/like")));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String method = request.getMethod();
        String path = request.getRequestURI();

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
        if (counters.size() > 20_000) {
            counters.clear();
        }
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

    private record Rule(String name, String label, int limit, Predicate<String> method, Predicate<String> path) {
    }

    private static final class Counter {
        private int count;
        private long windowStart = System.currentTimeMillis();

        synchronized int increment() {
            long now = System.currentTimeMillis();
            if (now - windowStart > WINDOW_MS) {
                count = 0;
                windowStart = now;
            }
            count++;
            return count;
        }
    }
}
