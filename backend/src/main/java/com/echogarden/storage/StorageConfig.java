package com.echogarden.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.net.URI;
import java.util.regex.Pattern;

/**
 * 图片存储选择：
 * - STORAGE_TYPE=local：本地 ./static/images
 * - STORAGE_TYPE=r2 或 auto（默认）且 R2 密钥齐全合法：Cloudflare R2
 * - 未配置或配置无效时（auto 模式）：自动回退本地，保证本地无密钥或配置有误也能正常上传
 */
@Configuration
public class StorageConfig {

    private static final Logger log = LoggerFactory.getLogger(StorageConfig.class);
    private static final Pattern ACCOUNT_ID_PATTERN = Pattern.compile("^[a-zA-Z0-9-]+$");

    @Bean
    public MediaStorageProvider mediaStorageProvider(
            @Value("${storage.type:auto}") String storageType,
            @Value("${storage.image-path:./static/images/}") String imagePath,
            @Value("${storage.public-base-url:}") String publicBaseUrl,
            @Value("${storage.r2.account-id:}") String r2AccountId,
            @Value("${storage.r2.endpoint:}") String r2Endpoint,
            @Value("${storage.r2.access-key-id:}") String r2AccessKeyId,
            @Value("${storage.r2.secret-access-key:}") String r2SecretAccessKey,
            @Value("${storage.r2.bucket:echogarden-images}") String r2Bucket
    ) throws IOException {
        String type = storageType == null ? "auto" : storageType.trim().toLowerCase();
        boolean r2CredentialsPresent = isPresent(r2AccessKeyId) && isPresent(r2SecretAccessKey)
                && (isPresent(r2Endpoint) || isPresent(r2AccountId));

        if (!"local".equals(type) && r2CredentialsPresent) {
            String endpoint = resolveEndpoint(r2Endpoint, r2AccountId);
            String invalidReason = validateEndpoint(endpoint, r2Endpoint, r2AccountId);
            if (invalidReason == null) {
                return new R2StorageProvider(endpoint, r2AccessKeyId.trim(),
                        r2SecretAccessKey.trim(), r2Bucket.trim(), publicBaseUrl);
            }
            if ("r2".equals(type)) {
                throw new IllegalStateException(invalidReason);
            }
            log.warn("{} — falling back to local image storage", invalidReason);
            return new LocalFileStorageProvider(imagePath, null, invalidReason);
        }

        String fallbackReason = null;
        if ("r2".equals(type) && !r2CredentialsPresent) {
            fallbackReason = "STORAGE_TYPE=r2 但缺少必要的 R2 配置（R2_ACCOUNT_ID / R2_ENDPOINT、R2_ACCESS_KEY_ID、R2_SECRET_ACCESS_KEY），已回退到本地存储";
            log.warn("STORAGE_TYPE=r2 but R2 credentials are missing "
                    + "(R2_ACCOUNT_ID/R2_ENDPOINT, R2_ACCESS_KEY_ID, R2_SECRET_ACCESS_KEY); "
                    + "falling back to local storage");
        } else {
            log.info("Using local image storage (R2 not configured)");
        }
        String localBaseUrl = "local".equals(type) ? publicBaseUrl : null;
        return new LocalFileStorageProvider(imagePath, localBaseUrl, fallbackReason);
    }

    private String resolveEndpoint(String r2Endpoint, String r2AccountId) {
        if (isPresent(r2Endpoint)) {
            return stripTrailingSlash(r2Endpoint.trim());
        }
        String account = r2AccountId.trim();
        if (account.startsWith("http://") || account.startsWith("https://")) {
            return stripTrailingSlash(account);
        }
        return "https://" + account + ".r2.cloudflarestorage.com";
    }

    private String validateEndpoint(String endpoint, String r2Endpoint, String r2AccountId) {
        if (!isPresent(r2Endpoint) && isPresent(r2AccountId)) {
            String account = r2AccountId.trim();
            if (!account.startsWith("http://") && !account.startsWith("https://")
                    && (account.startsWith("cfat_") || !ACCOUNT_ID_PATTERN.matcher(account).matches())) {
                return "R2_ACCOUNT_ID 填写有误：当前填的是 cfat_ API Token，请改为 Cloudflare 控制台的 32 位 Account ID（或直接填写 R2_ENDPOINT）并重启后端";
            }
        }
        try {
            URI uri = URI.create(endpoint);
            String scheme = uri.getScheme();
            if ((!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme))
                    || uri.getHost() == null || uri.getHost().isBlank()) {
                return "Invalid R2 endpoint URI: " + endpoint;
            }
        } catch (IllegalArgumentException e) {
            return "Malformed R2 endpoint URI: " + endpoint;
        }
        return null;
    }

    private String stripTrailingSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }
}
