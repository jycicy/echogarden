package com.echogarden.storage;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.client.config.ClientOverrideConfiguration;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.net.URI;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;

/**
 * Cloudflare R2 存储实现（S3 兼容接口）。
 * 密钥只从环境变量（.env）注入，绝不写进代码仓库。
 */
public class R2StorageProvider implements MediaStorageProvider {

    private static final Logger log = LoggerFactory.getLogger(R2StorageProvider.class);
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg", "gif", "webp");
    public static final String DEFAULT_PUBLIC_BASE_URL = "https://img.jycicy.dpdns.org/";

    private final S3Client s3Client;
    private final String bucket;
    private final String publicBaseUrl;

    public R2StorageProvider(String endpoint, String accessKeyId, String secretAccessKey,
                             String bucket, String publicBaseUrl) {
        this.bucket = bucket;
        String base = (publicBaseUrl == null || publicBaseUrl.isBlank())
                ? DEFAULT_PUBLIC_BASE_URL : publicBaseUrl;
        this.publicBaseUrl = base.endsWith("/") ? base : base + "/";
        this.s3Client = S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of("auto"))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKeyId, secretAccessKey)))
                .httpClient(UrlConnectionHttpClient.create())
                .overrideConfiguration(ClientOverrideConfiguration.builder()
                        .apiCallTimeout(Duration.ofSeconds(30))
                        .apiCallAttemptTimeout(Duration.ofSeconds(15))
                        .build())
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true)
                        .chunkedEncodingEnabled(false)
                        .build())
                .build();
        log.info("R2 storage enabled: bucket={}, publicBaseUrl={}", bucket, this.publicBaseUrl);
    }

    @PreDestroy
    public void close() {
        try {
            s3Client.close();
        } catch (Exception e) {
            log.debug("Failed to close S3Client: {}", e.getMessage());
        }
    }

    @Override
    public StoredObject store(String originalFilename, String contentType, byte[] data) {
        String ext = extractExtension(originalFilename, contentType);
        String datePrefix = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String fileKey = datePrefix + "_" + shortHash(data) + "_"
                + UUID.randomUUID().toString().substring(0, 8) + "." + ext;
        // Derive Content-Type solely from the validated extension rather than trusting client headers.
        String resolvedContentType = contentTypeFor(ext);
        try {
            s3Client.putObject(PutObjectRequest.builder()
                            .bucket(bucket)
                            .key(fileKey)
                            .contentType(resolvedContentType)
                            .contentLength((long) data.length)
                            .cacheControl("public, max-age=31536000, immutable")
                            .build(),
                    RequestBody.fromBytes(data));
        } catch (Exception e) {
            throw new IllegalStateException("上传图片到 R2 失败: " + e.getMessage(), e);
        }
        log.info("Stored R2 media asset: {} ({} bytes)", fileKey, data.length);
        return new StoredObject(fileKey, urlFor(fileKey), data.length);
    }

    @Override
    public void delete(String fileKey) {
        if (fileKey == null || fileKey.isBlank()) {
            return;
        }
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(bucket)
                    .key(fileKey)
                    .build());
        } catch (Exception e) {
            log.warn("Failed to delete R2 object {}: {}", fileKey, e.getMessage());
        }
    }

    @Override
    public String getStorageType() {
        return "r2";
    }

    @Override
    public String urlFor(String fileKey) {
        return publicBaseUrl + fileKey;
    }

    @Override
    public String publicBaseUrl() {
        return publicBaseUrl;
    }

    private String contentTypeFor(String ext) {
        return switch (ext) {
            case "jpg", "jpeg" -> "image/jpeg";
            default -> "image/" + ext;
        };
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
