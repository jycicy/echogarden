package com.echogarden.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_ADMIN_USER_ID = "adminUserId";
    public static final String ATTR_ADMIN_USERNAME = "adminUsername";
    public static final String ATTR_USER_ROLE = "userRole";

    private final JwtUtil jwtUtil;

    public AdminAuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        JwtUtil.Claims claims = jwtUtil.extractFromAuthorizationHeader(request.getHeader("Authorization"));
        if (claims == null) {
            writeError(response, HttpStatus.UNAUTHORIZED, "未登录或登录已过期，请重新登录");
            return false;
        }

        if (!"ADMIN".equalsIgnoreCase(claims.role())) {
            writeError(response, HttpStatus.FORBIDDEN, "需要管理员权限");
            return false;
        }

        request.setAttribute(ATTR_ADMIN_USER_ID, claims.userId());
        request.setAttribute(ATTR_ADMIN_USERNAME, claims.username());
        request.setAttribute(ATTR_USER_ROLE, claims.role());
        return true;
    }

    private void writeError(HttpServletResponse response, HttpStatus status, String message) throws Exception {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }
}
