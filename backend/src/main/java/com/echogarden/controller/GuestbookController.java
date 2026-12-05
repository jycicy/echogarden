package com.echogarden.controller;

import com.echogarden.entity.BlogUser;
import com.echogarden.security.JwtUtil;
import com.echogarden.service.AdminAuthService;
import com.echogarden.service.GuestbookService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/guestbook")
public class GuestbookController {

    private final GuestbookService guestbookService;
    private final JwtUtil jwtUtil;
    private final AdminAuthService authService;

    public GuestbookController(GuestbookService guestbookService, JwtUtil jwtUtil, AdminAuthService authService) {
        this.guestbookService = guestbookService;
        this.jwtUtil = jwtUtil;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(guestbookService.list(page, size));
    }

    @PostMapping
    public ResponseEntity<Object> create(
            HttpServletRequest request,
            @RequestBody Map<String, Object> body) {
        JwtUtil.Claims claims = jwtUtil.extractFromAuthorizationHeader(request.getHeader("Authorization"));
        BlogUser user = claims != null ? authService.getUserEntity(claims.userId()) : null;

        Long parentId = null;
        if (body.get("parentId") instanceof Number num) {
            parentId = num.longValue();
        }

        return ResponseEntity.ok(guestbookService.create(
                parentId,
                user,
                body.get("authorName") != null ? String.valueOf(body.get("authorName")) : null,
                body.get("authorEmail") != null ? String.valueOf(body.get("authorEmail")) : null,
                body.get("content") != null ? String.valueOf(body.get("content")) : ""
        ));
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<Map<String, Object>> like(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("likesCount", guestbookService.like(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id, HttpServletRequest request) {
        JwtUtil.Claims claims = jwtUtil.extractFromAuthorizationHeader(request.getHeader("Authorization"));
        if (claims == null) {
            throw new IllegalArgumentException("请先登录后再删除留言");
        }
        boolean isAdmin = "ADMIN".equalsIgnoreCase(claims.role());
        guestbookService.delete(id, claims.userId(), isAdmin);
        return ResponseEntity.ok(Map.of("message", "留言已删除"));
    }
}
