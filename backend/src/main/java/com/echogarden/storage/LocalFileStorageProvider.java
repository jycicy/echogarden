package com.echogarden.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;

/**
 * 本地文件系统存储实现（未配置 R2 密钥时的回退）
 */
public class LocalFileStorageProvider implements MediaStorageProvider {

    private static final Logger log = LoggerFactory.getLogger(LocalFileStorageProvider.class);
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg", "gif", "webp", "svg", "avif");

    private final Path baseDir;
    private final String publicBaseUrl;
    private final String fallbackReason;

    public LocalFileStorageProvider(String imagePath, String publicBaseUrl) throws IOException {
        this(imagePath, publicBaseUrl, null);
    }

    public LocalFileStorageProvider(String imagePath, String publicBaseUrl, String fallbackReason) throws IOException {
        this.baseDir = Paths.get(imagePath).toAbsolutePath().normalize();
        String base = (publicBaseUrl == null || publicBaseUrl.isBlank())
                ? "/api/images/" : publicBaseUrl;
        this.publicBaseUrl = base.endsWith("/") ? base : base + "/";
        this.fallbackReason = fallbackReason;
        Files.createDirectories(this.baseDir);
    }

    @Override
    public StoredObject store(String originalFilename, String contentType, byte[] data) {
        String ext = extractExtension(originalFilename, contentType);
        String datePrefix = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String hash = shortHash(data);
        String fileKey = datePrefix + "_" + hash + "_" + UUID.randomUUID().toString().substring(0, 8) + "." + ext;

        try {
            Path target = baseDir.resolve(fileKey).normalize();
            if (!target.startsWith(baseDir)) {
                throw new IllegalArgumentException("Invalid file path");
            }
            Files.write(target, data);
            String url = publicBaseUrl + fileKey;
            log.info("Stored local media asset: {} ({} bytes)", fileKey, data.length);
            return new StoredObject(fileKey, url, data.length);
        } catch (IOException e) {
            throw new RuntimeException("保存图片文件失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String fileKey) {
        if (fileKey == null || fileKey.isBlank()) {
            return;
        }
        try {
            Path target = baseDir.resolve(fileKey).normalize();
            if (target.startsWith(baseDir)) {
                Files.deleteIfExists(target);
            }
        } catch (IOException e) {
            log.warn("Failed to delete local media file {}: {}", fileKey, e.getMessage());
        }
    }

    @Override
    public String getStorageType() {
        return "local";
    }

    @Override
    public String urlFor(String fileKey) {
        return publicBaseUrl + fileKey;
    }

    @Override
    public String publicBaseUrl() {
        return publicBaseUrl;
    }

    @Override
    public String fallbackReason() {
        return fallbackReason;
    }

    private String extractExtension(String filename, String contentType) {
        if (filename != null && filename.contains(".")) {
            String ext = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
            if (ALLOWED_EXTENSIONS.contains(ext)) {
                return ext;
            }
        }
        if (contentType != null) {
            String lower = contentType.toLowerCase();
            if (lower.contains("png")) return "png";
            if (lower.contains("jpeg") || lower.contains("jpg")) return "jpg";
            if (lower.contains("gif")) return "gif";
            if (lower.contains("webp")) return "webp";
            if (lower.contains("svg")) return "svg";
            if (lower.contains("avif")) return "avif";
        }
        return "png";
    }

    private String shortHash(byte[] bytes) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(bytes);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 6; i++) {
                sb.append(String.format("%02x", digest[i]));
            }
            return sb.toString();
        } catch (Exception e) {
            return UUID.randomUUID().toString().substring(0, 12);
        }
    }
}
