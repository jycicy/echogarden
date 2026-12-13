package com.echogarden.security;

import com.echogarden.entity.BlogUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class UserAuthInterceptor implements HandlerInterceptor {

    private final CurrentUserResolver currentUserResolver;

    public UserAuthInterceptor(CurrentUserResolver currentUserResolver) {
        this.currentUserResolver = currentUserResolver;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        // 身份以 DB 当前状态为准：停用/删除的账号旧 token 不再生效，
        // 角色也取 DB 当前值（降权后立刻失去管理员删除等权限）。
        BlogUser user = currentUserResolver.resolveActiveUser(request);

        // 阅读类接口公开：游客可读，登录用户带上身份（用于 likedByMe）；
        // token 已失效时按游客处理，不拦阅读。
        if (isPublicRead(request)) {
            return true;
        }

        if (user == null) {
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
