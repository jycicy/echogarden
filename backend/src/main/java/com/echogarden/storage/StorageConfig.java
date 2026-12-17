package com.echogarden.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

/**
 * 图片存储选择：
 * - STORAGE_TYPE=local：本地 ./static/images
 * - STORAGE_TYPE=r2 或 auto（默认）且 R2 密钥齐全：Cloudflare R2
 * - 未配置 R2 密钥：自动回退本地，保证本地无密钥也能跑
 */
@Configuration
public class StorageConfig {

    private static final Logger log = LoggerFactory.getLogger(StorageConfig.class);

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
        boolean r2Configured = isPresent(r2AccessKeyId) && isPresent(r2SecretAccessKey)
                && (isPresent(r2Endpoint) || isPresent(r2AccountId));

        if (!"local".equals(type) && r2Configured) {
            String endpoint = isPresent(r2Endpoint)
                    ? r2Endpoint.trim()
                    : "https://" + r2AccountId.trim() + ".r2.cloudflarestorage.com";
            return new R2StorageProvider(endpoint, r2AccessKeyId.trim(),
                    r2SecretAccessKey.trim(), r2Bucket.trim(), publicBaseUrl);
        }

        if ("r2".equals(type) && !r2Configured) {
            log.warn("STORAGE_TYPE=r2 but R2 credentials are missing "
                    + "(R2_ACCOUNT_ID/R2_ENDPOINT, R2_ACCESS_KEY_ID, R2_SECRET_ACCESS_KEY); "
                    + "falling back to local storage");
        } else {
            log.info("Using local image storage (R2 not configured)");
        }
        return new LocalFileStorageProvider(imagePath, publicBaseUrl);
    }

    private boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }
}
