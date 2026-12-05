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
        if (claims == null) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("{\"error\":\"请先登录\"}");
            return false;
        }

        request.setAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID, claims.userId());
        request.setAttribute(AdminAuthInterceptor.ATTR_ADMIN_USERNAME, claims.username());
        request.setAttribute(AdminAuthInterceptor.ATTR_USER_ROLE, claims.role());
        return true;
    }
}
