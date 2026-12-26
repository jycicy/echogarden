package com.echogarden.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 本地静态目录用户头像存储服务（不上传至 Cloudflare R2）
 * 所有登录用户（普通用户与管理员）上传的自定义头像均存放在本地静态目录，
 * 并通过 /api/avatars/** 静态资源路径对外提供访问。
 */
@Service
public class LocalAvatarStorageService {

    private static final Logger log = LoggerFactory.getLogger(LocalAvatarStorageService.class);
    private static final long MAX_AVATAR_BYTES = 5L * 1024 * 1024;
    public static final String PUBLIC_PREFIX = "/api/avatars/";

    private final Path baseDir;

    public LocalAvatarStorageService(
            @Value("${storage.avatar-path:./static/avatars/}") String avatarPath) throws IOException {
        this.baseDir = Paths.get(avatarPath).toAbsolutePath().normalize();
        Files.createDirectories(this.baseDir);
        log.info("Initialized local static avatar directory: {}", this.baseDir);
    }

    public Path getBaseDir() {
        return baseDir;
    }

    /**
     * 校验图片魔数并保存至本地静态头像目录，返回可公开访问的 /api/avatars/... URL。
     */
    public String storeAvatar(Long userId, MultipartFile file) {
        if (userId == null) {
            throw new IllegalArgumentException("未登录或用户信息无效");
        }
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择要上传的头像图片");
        }
        if (file.getSize() > MAX_AVATAR_BYTES) {
            throw new IllegalArgumentException("头像图片大小不能超过 5MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            throw new IllegalArgumentException("仅支持上传 PNG、JPG、GIF 或 WebP 图片");
        }

        try {
            byte[] bytes = file.getBytes();
            MediaService.DetectedImage detected = MediaService.detectRasterImage(bytes);
            if (detected == null) {
                throw new IllegalArgumentException("文件内容不是受支持的图片格式（仅支持 PNG、JPG、GIF、WebP）");
            }

            String filename = "u" + userId + "_" + System.currentTimeMillis() + "_"
                    + UUID.randomUUID().toString().substring(0, 8) + "." + detected.ext();
            Path target = baseDir.resolve(filename).normalize();
            if (!target.startsWith(baseDir)) {
                throw new IllegalArgumentException("非法的头像文件路径");
            }

            Files.createDirectories(baseDir);
            Files.write(target, bytes);
            log.info("Stored local static avatar for user {}: {} ({} bytes)", userId, filename, bytes.length);
            return PUBLIC_PREFIX + filename;
        } catch (IOException e) {
            throw new RuntimeException("保存头像文件失败: " + e.getMessage(), e);
        }
    }

    /**
     * 判断给定 URL 是否为该用户本人存放在本地静态目录的头像。
     */
    public boolean isOwnLocalAvatar(String url, Long userId) {
        if (url == null || userId == null || !url.startsWith(PUBLIC_PREFIX)) {
            return false;
        }
        String filename = url.substring(PUBLIC_PREFIX.length());
        if (!filename.matches("^u" + userId + "_[a-zA-Z0-9_.-]+$")) {
            return false;
        }
        return !filename.contains("..");
    }

    /**
     * 若旧头像位于本地静态头像目录，则安全删除，避免磁盘残留孤儿文件。
     */
    public void deleteAvatarByUrl(String avatarUrl) {
        if (avatarUrl == null || !avatarUrl.startsWith(PUBLIC_PREFIX)) {
            return;
        }
        String filename = avatarUrl.substring(PUBLIC_PREFIX.length());
        if (!filename.matches("^[a-zA-Z0-9_.-]+$") || filename.contains("..")) {
            return;
        }
        try {
            Path target = baseDir.resolve(filename).normalize();
            if (target.startsWith(baseDir)) {
                Files.deleteIfExists(target);
            }
        } catch (IOException e) {
            log.warn("Failed to clean up old local avatar {}: {}", filename, e.getMessage());
        }
    }
}
