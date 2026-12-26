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
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.List;
import java.util.Map;

@Service
public class AdminAuthService {

    private static final Logger log = LoggerFactory.getLogger(AdminAuthService.class);

    public static final List<String> PRESET_AVATARS = List.of(
            "/avatars/pixel-cat.svg",
            "/avatars/pixel-ghost.svg",
            "/avatars/pixel-sprout.svg",
            "/avatars/pixel-bot.svg",
            "/avatars/pixel-fox.svg",
            "/avatars/pixel-moon.svg",
            "/avatars/pixel-coffee.svg",
            "/avatars/pixel-planet.svg"
    );

    public static boolean isPresetAvatar(String url) {
        return url != null && PRESET_AVATARS.contains(url);
    }

    public static String defaultPresetAvatarFor(String username) {
        if (username == null || username.isBlank()) {
            return PRESET_AVATARS.get(0);
        }
        int idx = Math.floorMod(username.trim().toLowerCase(Locale.ROOT).hashCode(), PRESET_AVATARS.size());
        return PRESET_AVATARS.get(idx);
    }

    private final BlogUserMapper blogUserMapper;
    private final AdminUserMapper adminUserMapper;
    private final JwtUtil jwtUtil;
    private final CaptchaService captchaService;
    private final LocalAvatarStorageService localAvatarStorageService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${blog.admin.username:admin}")
    private String defaultUsername;

    @Value("${blog.admin.password:}")
    private String defaultPassword;

    public AdminAuthService(BlogUserMapper blogUserMapper, AdminUserMapper adminUserMapper, JwtUtil jwtUtil,
                            CaptchaService captchaService, LocalAvatarStorageService localAvatarStorageService) {
        this.blogUserMapper = blogUserMapper;
        this.adminUserMapper = adminUserMapper;
        this.jwtUtil = jwtUtil;
        this.captchaService = captchaService;
        this.localAvatarStorageService = localAvatarStorageService;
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
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new IllegalArgumentException("两次输入的密码不一致");
        }

        String email = normalizeEmail(req.getEmail());
        if (email == null) {
            throw new IllegalArgumentException("邮箱不能为空");
        }
        validateEmailFormat(email);

        // 先校验并消费验证码，防止利用注册接口枚举已注册用户名/邮箱。
        captchaService.verifyAndConsume(CaptchaService.PURPOSE_REGISTER, req.getCaptchaId(), req.getCaptchaAnswer());

        assertUsernameAvailable(username, null);
        assertEmailAvailable(email, null);

        BlogUser user = new BlogUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setDisplayName(username);
        user.setAvatarUrl(defaultPresetAvatarFor(username));
        user.setRole("USER");
        user.setEmailVerified(false);
        user.setStatus("ACTIVE");
        user.setLastLoginAt(java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC));
        try {
            blogUserMapper.insert(user);
        } catch (DuplicateKeyException e) {
            // 并发注册撞唯一索引：返回明确的 400，而不是 500
            throw new IllegalArgumentException("该用户名或邮箱已被注册，请换一个重试");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        return Map.of("token", token, "user", toUserMap(user));
    }

    public Map<String, Object> login(String usernameOrEmail, String password) {
        String key = usernameOrEmail.trim();
        String lowerKey = key.toLowerCase(Locale.ROOT);
        // 用户名与邮箱都按大小写不敏感匹配；用 selectList 而不是 selectOne，
        // 历史遗留的大小写重复账号也不会抛 TooManyResults 变成 500。
        List<BlogUser> candidates = blogUserMapper.selectList(
                new LambdaQueryWrapper<BlogUser>()
                        .apply("LOWER(username) = {0}", lowerKey)
                        .or(w -> w.apply("email IS NOT NULL AND TRIM(email) <> '' AND LOWER(TRIM(email)) = {0}", lowerKey))
        );
        List<BlogUser> matched = new ArrayList<>();
        for (BlogUser candidate : candidates) {
            if (candidate.getPasswordHash() != null
                    && passwordEncoder.matches(password, candidate.getPasswordHash())) {
                matched.add(candidate);
            }
        }
        if (matched.isEmpty()) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        BlogUser user;
        if (matched.size() == 1) {
            user = matched.get(0);
        } else {
            // 多个历史账号同名（仅大小写不同）且密码都对：优先用户名大小写
            // 完全一致的那个；仍无法区分时拒绝登录，避免登错账号。
            List<BlogUser> exact = matched.stream()
                    .filter(u -> key.equals(u.getUsername()))
                    .toList();
            if (exact.size() != 1) {
                throw new IllegalArgumentException("账号存在大小写重复，请联系管理员处理");
            }
            user = exact.get(0);
        }
        if (user.getStatus() != null && !"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalArgumentException("该账号已被停用");
        }

        user.setLastLoginAt(java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC));
        blogUserMapper.updateById(user);

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        return Map.of("token", token, "user", toUserMap(user));
    }

    /** 邮箱统一规范化：trim + 小写，空白视为无邮箱。注册与改资料共用。 */
    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /** 与注册 DTO 一致的邮箱格式校验（服务层再验一遍，改资料没有 DTO 校验）。 */
    private void validateEmailFormat(String email) {
        if (email.length() > 120
                || !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("邮箱格式不正确");
        }
    }

    /** 用户名大小写不敏感唯一：Alice 与 alice 不能同时存在。 */
    private void assertUsernameAvailable(String username, Long excludeUserId) {
        LambdaQueryWrapper<BlogUser> query = new LambdaQueryWrapper<BlogUser>()
                .apply("LOWER(username) = {0}", username.toLowerCase(Locale.ROOT));
        if (excludeUserId != null) {
            query.ne(BlogUser::getId, excludeUserId);
        }
        if (blogUserMapper.selectCount(query) > 0) {
            throw new IllegalArgumentException("该用户名已被注册");
        }
    }

    /** 邮箱大小写不敏感唯一（email 入参须已 normalizeEmail）。 */
    private void assertEmailAvailable(String email, Long excludeUserId) {
        LambdaQueryWrapper<BlogUser> query = new LambdaQueryWrapper<BlogUser>()
                .apply("email IS NOT NULL AND TRIM(email) <> '' AND LOWER(TRIM(email)) = {0}", email);
        if (excludeUserId != null) {
            query.ne(BlogUser::getId, excludeUserId);
        }
        if (blogUserMapper.selectCount(query) > 0) {
            throw new IllegalArgumentException("该邮箱已被注册");
        }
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
            String trimmedName = displayName.trim();
            if (trimmedName.length() > 100) {
                throw new IllegalArgumentException("昵称长度不能超过 100 字符");
            }
            user.setDisplayName(trimmedName);
        }
        if (email != null) {
            // 与注册共用同一套 trim/小写/格式/唯一校验，不能靠改大小写
            // 绕过唯一性、制造登录歧义。留空表示清除邮箱（管理员可无邮箱）。
            String normalized = normalizeEmail(email);
            if (normalized != null) {
                validateEmailFormat(normalized);
                assertEmailAvailable(normalized, userId);
            }
            user.setEmail(normalized);
        }
        String previousAvatarUrl = user.getAvatarUrl();
        if (avatarUrl != null) {
            String trimmed = avatarUrl.trim();
            boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());
            boolean allowed = trimmed.isEmpty()
                    || isAdmin
                    || isPresetAvatar(trimmed)
                    || localAvatarStorageService.isOwnLocalAvatar(trimmed, userId);
            if (!allowed) {
                throw new IllegalArgumentException("仅支持选择系统像素头像或上传自定义头像");
            }
            user.setAvatarUrl(trimmed.isEmpty() ? null : trimmed);
        }
        if (bio != null) {
            String trimmedBio = bio.trim();
            if (trimmedBio.length() > 500) {
                throw new IllegalArgumentException("个人简介长度不能超过 500 字符");
            }
            user.setBio(trimmedBio);
        }
        try {
            blogUserMapper.updateById(user);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("该邮箱已被注册");
        }
        if (avatarUrl != null && previousAvatarUrl != null && !previousAvatarUrl.equals(user.getAvatarUrl())) {
            localAvatarStorageService.deleteAvatarByUrl(previousAvatarUrl);
        }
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
        m.put("emailVerified", Boolean.TRUE.equals(user.getEmailVerified()));
        m.put("status", user.getStatus() != null ? user.getStatus() : "ACTIVE");
        return m;
    }
}
