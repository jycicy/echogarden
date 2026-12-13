package com.echogarden.controller;

import com.echogarden.security.AdminAuthInterceptor;
import com.echogarden.service.ArticleCommentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 文章评论：游客可读，发表 / 回复 / 点赞 / 删除需要登录。
 */
@RestController
@RequestMapping("/api/articles/{slug}/comments")
public class ArticleCommentController {

    private final ArticleCommentService commentService;

    public ArticleCommentController(ArticleCommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list(
            @PathVariable String slug,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        Long userId = currentUserId(request);
        return ResponseEntity.ok(commentService.list(slug, page, size, userId));
    }

    @PostMapping
    public ResponseEntity<Object> create(
            @PathVariable String slug,
            @RequestBody Map<String, Object> body,
            HttpServletRequest request) {
        Long userId = currentUserId(request);
        if (userId == null) {
            return unauthorized();
        }
        Long parentId = body.get("parentId") instanceof Number num ? num.longValue() : null;
        String content = body.get("content") != null ? String.valueOf(body.get("content")) : "";
        return ResponseEntity.ok(commentService.create(slug, userId, parentId, content));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> delete(
            @PathVariable String slug,
            @PathVariable Long id,
            HttpServletRequest request) {
        Long userId = currentUserId(request);
        if (userId == null) {
            return unauthorized();
        }
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentRole(request));
        commentService.delete(slug, id, userId, isAdmin);
        return ResponseEntity.ok(Map.of("message", "评论已删除"));
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<Object> like(
            @PathVariable String slug,
            @PathVariable Long id,
            HttpServletRequest request) {
        Long userId = currentUserId(request);
        if (userId == null) {
            return unauthorized();
        }
        return ResponseEntity.ok(commentService.like(slug, id, userId));
    }

    /** 管理员隐藏评论（事后处理垃圾评论）。 */
    @PostMapping("/{id}/hide")
    public ResponseEntity<Object> hide(
            @PathVariable String slug,
            @PathVariable Long id,
            HttpServletRequest request) {
        return setHidden(slug, id, request, true);
    }

    /** 管理员恢复被隐藏的评论。 */
    @PostMapping("/{id}/restore")
    public ResponseEntity<Object> restore(
            @PathVariable String slug,
            @PathVariable Long id,
            HttpServletRequest request) {
        return setHidden(slug, id, request, false);
    }

    private ResponseEntity<Object> setHidden(String slug, Long id, HttpServletRequest request, boolean hidden) {
        Long userId = currentUserId(request);
        if (userId == null) {
            return unauthorized();
        }
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentRole(request));
        return ResponseEntity.ok(commentService.setHidden(slug, id, isAdmin, hidden));
    }

    private Long currentUserId(HttpServletRequest request) {
        Object value = request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID);
        return value instanceof Long id ? id : null;
    }

    private String currentRole(HttpServletRequest request) {
        Object value = request.getAttribute(AdminAuthInterceptor.ATTR_USER_ROLE);
        return value != null ? String.valueOf(value) : null;
    }

    private ResponseEntity<Object> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "请先登录后评论"));
    }
}
