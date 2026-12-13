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
public class AdminAuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_ADMIN_USER_ID = "adminUserId";
    public static final String ATTR_ADMIN_USERNAME = "adminUsername";
    public static final String ATTR_USER_ROLE = "userRole";

    private final CurrentUserResolver currentUserResolver;

    public AdminAuthInterceptor(CurrentUserResolver currentUserResolver) {
        this.currentUserResolver = currentUserResolver;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        // 管理员权限以 DB 当前角色为准，不信 token 里签发时的 role：
        // 被降权或停用后，旧 token 立刻失去管理员权限。
        BlogUser user = currentUserResolver.resolveActiveUser(request);
        if (user == null) {
            writeError(response, HttpStatus.UNAUTHORIZED, "未登录或登录已过期，请重新登录");
            return false;
        }

        if (!CurrentUserResolver.isAdmin(user)) {
            writeError(response, HttpStatus.FORBIDDEN, "需要管理员权限");
            return false;
        }

        return true;
    }

    private void writeError(HttpServletResponse response, HttpStatus status, String message) throws Exception {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }
}
