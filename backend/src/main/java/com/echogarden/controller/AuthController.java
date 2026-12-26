package com.echogarden.controller;

import com.echogarden.dto.ChangePasswordRequest;
import com.echogarden.dto.LoginRequest;
import com.echogarden.dto.RegisterRequest;
import com.echogarden.entity.BlogUser;
import com.echogarden.security.AdminAuthInterceptor;
import com.echogarden.service.AdminAuthService;
import com.echogarden.service.CaptchaService;
import com.echogarden.service.LocalAvatarStorageService;
import com.echogarden.util.RequestUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 统一用户认证与个人资料接口（支持普通用户注册登录与管理员登录）
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AdminAuthService authService;
    private final LocalAvatarStorageService localAvatarStorageService;
    private final CaptchaService captchaService;

    public AuthController(
            AdminAuthService authService,
            LocalAvatarStorageService localAvatarStorageService,
            CaptchaService captchaService) {
        this.authService = authService;
        this.localAvatarStorageService = localAvatarStorageService;
        this.captchaService = captchaService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @GetMapping("/captcha")
    public ResponseEntity<Map<String, Object>> captcha(HttpServletRequest request) {
        return ResponseEntity.ok(captchaService.create(
                CaptchaService.PURPOSE_REGISTER, RequestUtils.clientIp(request)));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request.getUsername(), request.getPassword()));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID);
        return ResponseEntity.ok(authService.getProfile(userId));
    }

    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(
            HttpServletRequest request,
            @RequestBody Map<String, String> body) {
        Long userId = (Long) request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID);
        return ResponseEntity.ok(authService.updateProfile(
                userId,
                body.get("displayName"),
                body.get("email"),
                body.get("avatarUrl"),
                body.get("bio")
        ));
    }

    @PostMapping("/avatar")
    public ResponseEntity<Map<String, Object>> uploadAvatar(
            HttpServletRequest request,
            @RequestParam("file") MultipartFile file) {
        Long userId = (Long) request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID);
        BlogUser user = authService.getUserEntity(userId);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "未登录或登录已过期"));
        }
        String localAvatarUrl = localAvatarStorageService.storeAvatar(userId, file);
        try {
            return ResponseEntity.ok(authService.updateProfile(userId, null, null, localAvatarUrl, null));
        } catch (RuntimeException ex) {
            localAvatarStorageService.deleteAvatarByUrl(localAvatarUrl);
            throw ex;
        }
    }

    @PutMapping("/password")
    public ResponseEntity<Map<String, Object>> changePassword(
            HttpServletRequest request,
            @Valid @RequestBody ChangePasswordRequest body) {
        Long userId = (Long) request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID);
        authService.changePassword(userId, body.getOldPassword(), body.getNewPassword());
        return ResponseEntity.ok(Map.of("message", "密码修改成功"));
    }
}
