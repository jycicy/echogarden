package com.echogarden.storage;

/**
 * 媒体存储抽象接口：当前由本地文件系统实现，后续可无痛替换为 Cloudflare R2 / S3 实现
 */
public interface MediaStorageProvider {

    StoredObject store(String originalFilename, String contentType, byte[] data);

    void delete(String fileKey);

    String getStorageType();

    record StoredObject(String fileKey, String url, long sizeBytes) {
    }
}
