package com.echogarden.config;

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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitConfig extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitConfig.class);

    // 每个 IP 每分钟最大请求数
    private static final int MAX_REQUESTS_PER_MINUTE = 30;
    // 清理间隔（毫秒）
    private static final long CLEANUP_INTERVAL = 60000;

    // IP -> 请求计数器
    private final ConcurrentHashMap<String, RequestCounter> requestCounts = new ConcurrentHashMap<>();
    private long lastCleanup = System.currentTimeMillis();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();
        // 只对 chat API 限流
        if (!path.startsWith("/api/chat")) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = getClientIp(request);
        cleanupIfNeeded();

        RequestCounter counter = requestCounts.computeIfAbsent(clientIp, k -> new RequestCounter());
        int currentCount = counter.increment();

        if (currentCount > MAX_REQUESTS_PER_MINUTE) {
            log.warn("Rate limit exceeded for IP: {}", clientIp);
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write(
                    "{\"error\":\"请求过于频繁，请稍后再试\",\"retryAfter\":60}"
            );
            return;
        }

        // 添加限流信息到响应头
        response.setHeader("X-RateLimit-Limit", String.valueOf(MAX_REQUESTS_PER_MINUTE));
        response.setHeader("X-RateLimit-Remaining",
                String.valueOf(Math.max(0, MAX_REQUESTS_PER_MINUTE - currentCount)));

        filterChain.doFilter(request, response);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private void cleanupIfNeeded() {
        long now = System.currentTimeMillis();
        if (now - lastCleanup > CLEANUP_INTERVAL) {
            requestCounts.clear();
            lastCleanup = now;
        }
    }

    private static class RequestCounter {
        private final AtomicInteger count = new AtomicInteger(0);
        private volatile long windowStart = System.currentTimeMillis();

        int increment() {
            long now = System.currentTimeMillis();
            // 如果窗口已过期，重置计数器
            if (now - windowStart > 60000) {
                count.set(1);
                windowStart = now;
                return 1;
            }
            return count.incrementAndGet();
        }
    }
}
