package com.echogarden.controller;

import com.echogarden.entity.BlogUser;
import com.echogarden.security.AdminAuthInterceptor;
import com.echogarden.security.CurrentUserResolver;
import com.echogarden.service.AdminAuthService;
import com.echogarden.service.ContentLikeService;
import com.echogarden.service.GuestbookService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/guestbook")
public class GuestbookController {

    private final GuestbookService guestbookService;
    private final AdminAuthService authService;
    private final ContentLikeService contentLikeService;

    public GuestbookController(GuestbookService guestbookService,
                               AdminAuthService authService,
                               ContentLikeService contentLikeService) {
        this.guestbookService = guestbookService;
        this.authService = authService;
        this.contentLikeService = contentLikeService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "latest") String sort,
            @RequestParam(required = false) String filter,
            HttpServletRequest request) {
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentRole(request));
        return ResponseEntity.ok(guestbookService.list(page, size, currentUserId(request), isAdmin, sort, filter));
    }

    @PostMapping
    public ResponseEntity<Object> create(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        Long userId = currentUserId(request);
        if (userId == null) {
            return unauthorized("请先登录后留言");
        }
        BlogUser user = CurrentUserResolver.getCachedUser(request);
        if (user == null) {
            user = authService.getUserEntity(userId);
        }
        if (user == null) {
            return unauthorized("登录已失效，请重新登录");
        }
        Long parentId = body.get("parentId") instanceof Number num ? num.longValue() : null;
        String content = body.get("content") != null ? String.valueOf(body.get("content")) : "";
        String mood = body.get("mood") != null ? String.valueOf(body.get("mood")) : null;
        return ResponseEntity.ok(guestbookService.create(parentId, user, content, mood));
    }

    @PatchMapping("/{id}/pin")
    public ResponseEntity<Object> togglePin(@PathVariable Long id, HttpServletRequest request) {
        Long userId = currentUserId(request);
        if (userId == null) {
            return unauthorized("请先登录");
        }
        BlogUser user = CurrentUserResolver.getCachedUser(request);
        if (user == null) {
            user = authService.getUserEntity(userId);
        }
        if (user == null) {
            return unauthorized("登录已失效，请重新登录");
        }
        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "仅管理员可置顶留言"));
        }
        return ResponseEntity.ok(guestbookService.togglePin(id));
    }

    @PostMapping("/{id}/like")
    @CacheEvict(value = "portalOverview", allEntries = true)
    public ResponseEntity<Object> like(@PathVariable Long id, HttpServletRequest request) {
        Long userId = currentUserId(request);
        if (userId == null) {
            return unauthorized("请先登录后点赞");
        }
        return ResponseEntity.ok(contentLikeService.toggle(
                userId, ContentLikeService.TYPE_GUESTBOOK_MESSAGE, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = currentUserId(request);
        if (userId == null) {
            return unauthorized("请先登录后再删除留言");
        }
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentRole(request));
        guestbookService.delete(id, userId, isAdmin);
        return ResponseEntity.ok(Map.of("message", "留言已删除"));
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
