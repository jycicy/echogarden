package com.echogarden.controller;

import com.echogarden.entity.BlogUser;
import com.echogarden.security.AdminAuthInterceptor;
import com.echogarden.security.CurrentUserResolver;
import com.echogarden.service.AdminAuthService;
import com.echogarden.service.ContentLikeService;
import com.echogarden.service.MomentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/moments")
public class MomentController {

    private final MomentService momentService;
    private final AdminAuthService authService;
    private final ContentLikeService contentLikeService;

    public MomentController(MomentService momentService,
                            AdminAuthService authService,
                            ContentLikeService contentLikeService) {
        this.momentService = momentService;
        this.authService = authService;
        this.contentLikeService = contentLikeService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "15") int size,
            HttpServletRequest request) {
        return ResponseEntity.ok(momentService.list(page, size, currentUserId(request)));
    }

    @PostMapping("/{id}/like")
    @CacheEvict(value = "portalOverview", allEntries = true)
    public ResponseEntity<Object> like(@PathVariable Long id, HttpServletRequest request) {
        Long userId = currentUserId(request);
        if (userId == null) {
            return unauthorized("请先登录后点赞");
        }
        return ResponseEntity.ok(contentLikeService.toggle(
                userId, ContentLikeService.TYPE_MOMENT, id));
    }

    @PostMapping("/comments/{commentId}/like")
    public ResponseEntity<Object> likeComment(@PathVariable Long commentId, HttpServletRequest request) {
        Long userId = currentUserId(request);
        if (userId == null) {
            return unauthorized("请先登录后点赞");
        }
        return ResponseEntity.ok(contentLikeService.toggle(
                userId, ContentLikeService.TYPE_MOMENT_COMMENT, commentId));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<Object> comment(
            @PathVariable Long id,
            HttpServletRequest request,
            @RequestBody Map<String, String> body) {
        Long userId = currentUserId(request);
        if (userId == null) {
            return unauthorized("请先登录后评论");
        }
        BlogUser user = CurrentUserResolver.getCachedUser(request);
        if (user == null) {
            user = authService.getUserEntity(userId);
        }
        if (user == null) {
            return unauthorized("登录已失效，请重新登录");
        }
        return ResponseEntity.ok(momentService.addComment(id, user, body.get("content")));
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Object> deleteComment(@PathVariable Long commentId, HttpServletRequest request) {
        Long userId = currentUserId(request);
        if (userId == null) {
            return unauthorized("请先登录后再删除评论");
        }
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentRole(request));
        momentService.deleteComment(commentId, userId, isAdmin);
        return ResponseEntity.ok(Map.of("message", "评论已删除"));
    }

    private Long currentUserId(HttpServletRequest request) {
        Object value = request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID);
        return value instanceof Long id ? id : null;
    }

    private String currentRole(HttpServletRequest request) {
        Object value = request.getAttribute(AdminAuthInterceptor.ATTR_USER_ROLE);
        return value != null ? String.valueOf(value) : null;
    }

    private ResponseEntity<Object> unauthorized(String message) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", message));
    }
}
