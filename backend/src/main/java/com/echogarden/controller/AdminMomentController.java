package com.echogarden.controller;

import com.echogarden.entity.BlogUser;
import com.echogarden.security.AdminAuthInterceptor;
import com.echogarden.service.AdminAuthService;
import com.echogarden.service.MomentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/moments")
public class AdminMomentController {

    private final MomentService momentService;
    private final AdminAuthService authService;

    public AdminMomentController(MomentService momentService, AdminAuthService authService) {
        this.momentService = momentService;
        this.authService = authService;
    }

    @PostMapping
    @SuppressWarnings("unchecked")
    public ResponseEntity<Object> create(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID);
        BlogUser user = authService.getUserEntity(userId);
        List<String> images = body.get("images") instanceof List<?> list
                ? list.stream().map(String::valueOf).toList()
                : List.of();
        Boolean isPinned = body.get("isPinned") instanceof Boolean b ? b : false;
        return ResponseEntity.ok(momentService.create(
                user,
                body.get("content") != null ? String.valueOf(body.get("content")) : "",
                images,
                body.get("mood") != null ? String.valueOf(body.get("mood")) : null,
                body.get("location") != null ? String.valueOf(body.get("location")) : null,
                isPinned
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        momentService.deleteMoment(id);
        return ResponseEntity.ok(Map.of("message", "动态已删除"));
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Map<String, Object>> deleteComment(@PathVariable Long commentId) {
        momentService.deleteComment(commentId, null, true);
        return ResponseEntity.ok(Map.of("message", "评论已删除"));
    }
}
