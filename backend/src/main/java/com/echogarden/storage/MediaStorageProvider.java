package com.echogarden.storage;

/**
 * 媒体存储抽象接口：本地文件系统或 Cloudflare R2（S3 兼容）实现，
 * 由 StorageConfig 按配置选择，未配置 R2 密钥时回退本地。
 */
public interface MediaStorageProvider {

    StoredObject store(String originalFilename, String contentType, byte[] data);

    void delete(String fileKey);

    String getStorageType();

    /** 已存储文件 key 对应的公开访问 URL */
    String urlFor(String fileKey);

    /** 公开访问 URL 前缀（本地为 /api/images/，R2 为公开域名） */
    String publicBaseUrl();

    record StoredObject(String fileKey, String url, long sizeBytes) {
    }
}
