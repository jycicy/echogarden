package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.echogarden.entity.AdminUser;
import com.echogarden.mapper.AdminUserMapper;
import com.echogarden.security.JwtUtil;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AdminAuthService {

    private static final Logger log = LoggerFactory.getLogger(AdminAuthService.class);

    private final AdminUserMapper adminUserMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${blog.admin.username:admin}")
    private String defaultUsername;

    @Value("${blog.admin.password:admin123}")
    private String defaultPassword;

    public AdminAuthService(AdminUserMapper adminUserMapper, JwtUtil jwtUtil) {
        this.adminUserMapper = adminUserMapper;
        this.jwtUtil = jwtUtil;
    }

    @PostConstruct
    public void ensureDefaultAdmin() {
        try {
            Long count = adminUserMapper.selectCount(null);
            if (count == null || count == 0) {
                AdminUser admin = new AdminUser();
                admin.setUsername(defaultUsername);
                admin.setPasswordHash(passwordEncoder.encode(defaultPassword));
                admin.setDisplayName("jycicy");
                adminUserMapper.insert(admin);
                log.info("Initialized default admin user: {}", defaultUsername);
            }
        } catch (Exception e) {
            log.warn("Could not initialize default admin user on startup: {}", e.getMessage());
        }
    }

    public Map<String, Object> login(String username, String password) {
        AdminUser user = adminUserMapper.selectOne(
                new LambdaQueryWrapper<AdminUser>().eq(AdminUser::getUsername, username.trim())
        );
        if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return Map.of(
                "token", token,
                "user", Map.of(
                        "id", user.getId(),
                        "username", user.getUsername(),
                        "displayName", user.getDisplayName() != null ? user.getDisplayName() : user.getUsername()
                )
        );
    }

    public Map<String, Object> getProfile(Long userId) {
        AdminUser user = adminUserMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("管理员不存在");
        }
        return Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "displayName", user.getDisplayName() != null ? user.getDisplayName() : user.getUsername()
        );
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        AdminUser user = adminUserMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("管理员不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("当前密码不正确");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        adminUserMapper.updateById(user);
    }
}
