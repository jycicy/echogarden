package com.echogarden.service;

import com.echogarden.controller.AuthController;
import com.echogarden.entity.BlogUser;
import com.echogarden.mapper.AdminUserMapper;
import com.echogarden.mapper.BlogUserMapper;
import com.echogarden.security.AdminAuthInterceptor;
import com.echogarden.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvatarPolicyTest {

    @Mock
    private BlogUserMapper blogUserMapper;

    @Mock
    private AdminUserMapper adminUserMapper;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private CaptchaService captchaService;

    @TempDir
    private Path tempDir;

    private AdminAuthService authService;
    private AuthController authController;

    @BeforeEach
    void setUp() throws IOException {
        LocalAvatarStorageService avatarStorage = new LocalAvatarStorageService(tempDir.toString());
        authService = new AdminAuthService(blogUserMapper, adminUserMapper, jwtUtil, captchaService, avatarStorage);
        authController = new AuthController(authService, avatarStorage, captchaService);
    }

    @Test
    void regularUserCanUploadCustomAvatarToLocalStorage() {
        BlogUser user = user(11L, "USER");
        when(blogUserMapper.selectById(11L)).thenReturn(user);

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID)).thenReturn(11L);

        ResponseEntity<Map<String, Object>> resp = authController.uploadAvatar(request, pngFile());

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        String avatarUrl = (String) resp.getBody().get("avatarUrl");
        assertTrue(avatarUrl.startsWith("/api/avatars/u11_"));
        assertTrue(avatarUrl.endsWith(".png"));
        verify(blogUserMapper).updateById(any(BlogUser.class));
    }

    @Test
    void adminAllowedToUploadCustomAvatar() {
        BlogUser admin = user(1L, "ADMIN");
        when(blogUserMapper.selectById(1L)).thenReturn(admin);

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_USER_ID)).thenReturn(1L);

        ResponseEntity<Map<String, Object>> resp = authController.uploadAvatar(request, pngFile());

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        String avatarUrl = (String) resp.getBody().get("avatarUrl");
        assertTrue(avatarUrl.startsWith("/api/avatars/u1_"));
        verify(blogUserMapper).updateById(any(BlogUser.class));
    }

    @Test
    void regularUserCanSelectPresetAvatarOnly() {
        BlogUser user = user(12L, "USER");
        when(blogUserMapper.selectById(12L)).thenReturn(user);

        Map<String, Object> updated = authService.updateProfile(
                12L, null, null, "/avatars/pixel-ghost.svg", null);
        assertEquals("/avatars/pixel-ghost.svg", updated.get("avatarUrl"));
        verify(blogUserMapper).updateById(any(BlogUser.class));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.updateProfile(12L, null, null, "https://evil.example/a.png", null)
        );
        assertTrue(ex.getMessage().contains("系统像素头像"));
    }

    @Test
    void adminCanSetCustomAvatarUrlInProfile() {
        BlogUser admin = user(1L, "ADMIN");
        when(blogUserMapper.selectById(1L)).thenReturn(admin);

        Map<String, Object> updated = authService.updateProfile(
                1L, null, null, "https://img.jycicy.dpdns.org/custom.webp", null);
        assertEquals("https://img.jycicy.dpdns.org/custom.webp", updated.get("avatarUrl"));
    }

    private MockMultipartFile pngFile() {
        byte[] png = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
        return new MockMultipartFile("file", "pic.png", "image/png", png);
    }

    private BlogUser user(Long id, String role) {
        BlogUser u = new BlogUser();
        u.setId(id);
        u.setUsername("u" + id);
        u.setDisplayName("User " + id);
        u.setRole(role);
        u.setStatus("ACTIVE");
        return u;
    }
}
