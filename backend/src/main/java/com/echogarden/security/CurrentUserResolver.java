package com.echogarden.security;

import com.echogarden.entity.BlogUser;
import com.echogarden.mapper.BlogUserMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

/**
 * JWT 只证明“签发时是谁”，权限以数据库当前状态为准：
 * 每次带 token 的请求都回查 blog_user，账号被停用/删除或角色被降级后，
 * 旧 token 立即失效，不必等到过期。请求属性里写入的也是 DB 当前值。
 */
@Component
public class CurrentUserResolver {

    private final JwtUtil jwtUtil;
    private final BlogUserMapper blogUserMapper;

    public CurrentUserResolver(JwtUtil jwtUtil, BlogUserMapper blogUserMapper) {
        this.jwtUtil = jwtUtil;
        this.blogUserMapper = blogUserMapper;
    }

    /**
     * 解析当前 ACTIVE 用户并把 DB 当前 id/用户名/角色写入请求属性。
     * 无 token、token 无效、用户不存在或已停用时返回 null（不写属性）。
     */
    public BlogUser resolveActiveUser(HttpServletRequest request) {
        JwtUtil.Claims claims = jwtUtil.extractFromAuthorizationHeader(request.getHeader("Authorization"));
        if (claims == null || claims.userId() == null) {
            return null;
        }
        BlogUser user = blogUserMapper.selectById(claims.userId());
        if (user == null || !isActive(user)) {
            return null;
        }
        request.setAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID, user.getId());
        request.setAttribute(AdminAuthInterceptor.ATTR_ADMIN_USERNAME, user.getUsername());
        request.setAttribute(AdminAuthInterceptor.ATTR_USER_ROLE,
                user.getRole() != null ? user.getRole() : "USER");
        return user;
    }

    public static boolean isActive(BlogUser user) {
        // 历史数据 status 可能为 null，按 ACTIVE 处理；显式停用才拒绝
        return user.getStatus() == null || "ACTIVE".equalsIgnoreCase(user.getStatus());
    }

    public static boolean isAdmin(BlogUser user) {
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }
}
