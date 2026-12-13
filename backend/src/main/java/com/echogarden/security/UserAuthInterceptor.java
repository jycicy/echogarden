package com.echogarden.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class UserAuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public UserAuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        JwtUtil.Claims claims = jwtUtil.extractFromAuthorizationHeader(request.getHeader("Authorization"));
        if (claims != null) {
            request.setAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID, claims.userId());
            request.setAttribute(AdminAuthInterceptor.ATTR_ADMIN_USERNAME, claims.username());
            request.setAttribute(AdminAuthInterceptor.ATTR_USER_ROLE, claims.role());
        }

        // 阅读类接口公开：游客可读，登录用户带上身份（用于 likedByMe）
        if (isPublicRead(request)) {
            return true;
        }

        if (claims == null) {
            reject(response);
            return false;
        }
        return true;
    }

    private boolean isPublicRead(HttpServletRequest request) {
        String method = request.getMethod();
        boolean readOnly = HttpMethod.GET.matches(method) || HttpMethod.HEAD.matches(method);
        if (!readOnly) {
            return false;
        }
        String path = request.getRequestURI();
        return path.equals("/api/guestbook") || path.startsWith("/api/guestbook/")
                || path.equals("/api/moments") || path.startsWith("/api/moments/")
                || path.equals("/api/articles") || path.startsWith("/api/articles/");
    }

    private void reject(HttpServletResponse response) throws Exception {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"error\":\"请先登录\"}");
    }
}
