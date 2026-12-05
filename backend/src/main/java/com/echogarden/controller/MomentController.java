package com.echogarden.controller;

import com.echogarden.entity.BlogUser;
import com.echogarden.security.JwtUtil;
import com.echogarden.service.AdminAuthService;
import com.echogarden.service.MomentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/moments")
public class MomentController {

    private final MomentService momentService;
    private final JwtUtil jwtUtil;
    private final AdminAuthService authService;

    public MomentController(MomentService momentService, JwtUtil jwtUtil, AdminAuthService authService) {
        this.momentService = momentService;
        this.jwtUtil = jwtUtil;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "15") int size) {
        return ResponseEntity.ok(momentService.list(page, size));
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<Map<String, Object>> like(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("likesCount", momentService.like(id)));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<Object> comment(
            @PathVariable Long id,
            HttpServletRequest request,
            @RequestBody Map<String, String> body) {
        JwtUtil.Claims claims = jwtUtil.extractFromAuthorizationHeader(request.getHeader("Authorization"));
        BlogUser user = claims != null ? authService.getUserEntity(claims.userId()) : null;
        return ResponseEntity.ok(momentService.addComment(
                id,
                user,
                body.get("authorName"),
                body.get("content")
        ));
    }
}
