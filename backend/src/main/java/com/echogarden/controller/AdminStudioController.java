package com.echogarden.controller;

import com.echogarden.security.AdminAuthInterceptor;
import com.echogarden.service.AdminStudioService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminStudioController {

    private final AdminStudioService adminStudioService;

    public AdminStudioController(AdminStudioService adminStudioService) {
        this.adminStudioService = adminStudioService;
    }

    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> overview() {
        return ResponseEntity.ok(adminStudioService.getOverview());
    }

    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> listUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "30") int size,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(adminStudioService.listUsers(page, size, q, role, status));
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<Map<String, Object>> updateUserStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID);
        return ResponseEntity.ok(adminStudioService.updateUserStatus(id, operatorId, body.get("status")));
    }

    @PatchMapping("/users/{id}/role")
    public ResponseEntity<Map<String, Object>> updateUserRole(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID);
        return ResponseEntity.ok(adminStudioService.updateUserRole(id, operatorId, body.get("role")));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID);
        adminStudioService.deleteUser(id, operatorId);
        return ResponseEntity.ok(Map.of("message", "用户已删除"));
    }
}
