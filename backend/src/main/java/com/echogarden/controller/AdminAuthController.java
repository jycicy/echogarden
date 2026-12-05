package com.echogarden.controller;

import com.echogarden.dto.ChangePasswordRequest;
import com.echogarden.dto.LoginRequest;
import com.echogarden.security.AdminAuthInterceptor;
import com.echogarden.service.AdminAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    public AdminAuthController(AdminAuthService adminAuthService) {
        this.adminAuthService = adminAuthService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(adminAuthService.loginAdminOnly(request.getUsername(), request.getPassword()));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID);
        return ResponseEntity.ok(adminAuthService.getProfile(userId));
    }

    @PutMapping("/password")
    public ResponseEntity<Map<String, Object>> changePassword(
            HttpServletRequest request,
            @Valid @RequestBody ChangePasswordRequest body) {
        Long userId = (Long) request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID);
        adminAuthService.changePassword(userId, body.getOldPassword(), body.getNewPassword());
        return ResponseEntity.ok(Map.of("message", "密码修改成功"));
    }
}
