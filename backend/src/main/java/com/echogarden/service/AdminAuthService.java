package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.echogarden.dto.RegisterRequest;
import com.echogarden.entity.AdminUser;
import com.echogarden.entity.BlogUser;
import com.echogarden.mapper.AdminUserMapper;
import com.echogarden.mapper.BlogUserMapper;
import com.echogarden.security.JwtUtil;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminAuthService {

    private static final Logger log = LoggerFactory.getLogger(AdminAuthService.class);

    private final BlogUserMapper blogUserMapper;
    private final AdminUserMapper adminUserMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${blog.admin.username:admin}")
    private String defaultUsername;

    @Value("${blog.admin.password:}")
    private String defaultPassword;

    public AdminAuthService(BlogUserMapper blogUserMapper, AdminUserMapper adminUserMapper, JwtUtil jwtUtil) {
        this.blogUserMapper = blogUserMapper;
        this.adminUserMapper = adminUserMapper;
        this.jwtUtil = jwtUtil;
    }

    @PostConstruct
    public void ensureDefaultAdmin() {
        try {
            Long userCount = blogUserMapper.selectCount(null);
            if (userCount == null || userCount == 0) {
                // Migrate existing admin_user rows if present
                List<AdminUser> legacyAdmins = adminUserMapper.selectList(null);
                if (legacyAdmins != null && !legacyAdmins.isEmpty()) {
                    for (AdminUser legacy : legacyAdmins) {
                        BlogUser migrated = new BlogUser();
                        migrated.setUsername(legacy.getUsername());
                        migrated.setPasswordHash(legacy.getPasswordHash());
                        migrated.setDisplayName(legacy.getDisplayName() != null ? legacy.getDisplayName() : "jycicy");
                        migrated.setAvatarUrl("/avatar.jpg");
                        migrated.setRole("ADMIN");
                        blogUserMapper.insert(migrated);
                    }
                    log.info("Migrated {} legacy admin user(s) into blog_user", legacyAdmins.size());
                } else {
                    if (defaultPassword == null || defaultPassword.length() < 12) {
                        throw new IllegalStateException(
                                "ADMIN_PASSWORD must be set to at least 12 characters before first startup creates the admin user");
                    }
                    BlogUser admin = new BlogUser();
                    admin.setUsername(defaultUsername);
                    admin.setPasswordHash(passwordEncoder.encode(defaultPassword));
                    admin.setDisplayName("jycicy");
                    admin.setAvatarUrl("/avatar.jpg");
                    admin.setRole("ADMIN");
                    blogUserMapper.insert(admin);
                    log.info("Initialized default ADMIN user in blog_user: {}", defaultUsername);
                }
            }
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Could not initialize blog_user on startup: {}", e.getMessage());
        }
    }

    public Map<String, Object> register(RegisterRequest req) {
        String username = req.getUsername().trim();
        if (!username.matches("^[a-zA-Z0-9_.-]+$")) {
            throw new IllegalArgumentException("用户名仅支持字母、数字、下划线、点或短横线");
        }
        BlogUser existing = blogUserMapper.selectOne(
                new LambdaQueryWrapper<BlogUser>().eq(BlogUser::getUsername, username)
        );
        if (existing != null) {
            throw new IllegalArgumentException("该用户名已被注册");
        }

        String email = req.getEmail() != null && !req.getEmail().isBlank() ? req.getEmail().trim() : null;
        if (email != null) {
            BlogUser emailUsed = blogUserMapper.selectOne(
                    new LambdaQueryWrapper<BlogUser>().eq(BlogUser::getEmail, email)
            );
            if (emailUsed != null) {
                throw new IllegalArgumentException("该邮箱已被使用");
            }
        }

        BlogUser user = new BlogUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        String display = req.getDisplayName() != null && !req.getDisplayName().isBlank()
                ? req.getDisplayName().trim()
                : username;
        user.setDisplayName(display);
        user.setRole("USER");
        blogUserMapper.insert(user);

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        return Map.of("token", token, "user", toUserMap(user));
    }

    public Map<String, Object> login(String usernameOrEmail, String password) {
        String key = usernameOrEmail.trim();
        BlogUser user = blogUserMapper.selectOne(
                new LambdaQueryWrapper<BlogUser>()
                        .eq(BlogUser::getUsername, key)
                        .or()
                        .eq(BlogUser::getEmail, key)
        );
        if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        return Map.of("token", token, "user", toUserMap(user));
    }

    public Map<String, Object> loginAdminOnly(String username, String password) {
        Map<String, Object> res = login(username, password);
        @SuppressWarnings("unchecked")
        Map<String, Object> user = (Map<String, Object>) res.get("user");
        if (!"ADMIN".equalsIgnoreCase(String.valueOf(user.get("role")))) {
            throw new IllegalArgumentException("该账号不是管理员账号");
        }
        return res;
    }

    public BlogUser getUserEntity(Long userId) {
        if (userId == null) return null;
        return blogUserMapper.selectById(userId);
    }

    public Map<String, Object> getProfile(Long userId) {
        BlogUser user = blogUserMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return toUserMap(user);
    }

    public Map<String, Object> updateProfile(Long userId, String displayName, String email, String avatarUrl, String bio) {
        BlogUser user = blogUserMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (displayName != null && !displayName.isBlank()) {
            user.setDisplayName(displayName.trim());
        }
        if (email != null) {
            user.setEmail(email.isBlank() ? null : email.trim());
        }
        if (avatarUrl != null) {
            user.setAvatarUrl(avatarUrl.isBlank() ? null : avatarUrl.trim());
        }
        if (bio != null) {
            user.setBio(bio.trim());
        }
        blogUserMapper.updateById(user);
        return toUserMap(user);
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        BlogUser user = blogUserMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("当前密码不正确");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        blogUserMapper.updateById(user);
    }

    public Map<String, Object> toUserMap(BlogUser user) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", user.getId());
        m.put("username", user.getUsername());
        m.put("displayName", user.getDisplayName() != null ? user.getDisplayName() : user.getUsername());
        m.put("email", user.getEmail() != null ? user.getEmail() : "");
        m.put("avatarUrl", user.getAvatarUrl() != null ? user.getAvatarUrl() : "");
        m.put("bio", user.getBio() != null ? user.getBio() : "");
        m.put("role", user.getRole() != null ? user.getRole() : "USER");
        return m;
    }
}
