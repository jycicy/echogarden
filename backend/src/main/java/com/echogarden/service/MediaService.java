package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echogarden.entity.MediaAsset;
import com.echogarden.mapper.MediaAssetMapper;
import com.echogarden.storage.MediaStorageProvider;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
public class MediaService {

    private static final long MAX_IMAGE_BYTES = 10L * 1024 * 1024;

    private final MediaStorageProvider storageProvider;
    private final MediaAssetMapper mediaAssetMapper;

    public MediaService(MediaStorageProvider storageProvider, MediaAssetMapper mediaAssetMapper) {
        this.storageProvider = storageProvider;
        this.mediaAssetMapper = mediaAssetMapper;
    }

    public MediaAsset uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择要上传的图片文件");
        }
        if (file.getSize() > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException("图片大小不能超过 10MB");
        }
        String contentType = file.getContentType();
        if (contentType != null && !contentType.toLowerCase().startsWith("image/")) {
            throw new IllegalArgumentException("仅支持上传图片格式文件");
        }

        try {
            byte[] bytes = file.getBytes();
            MediaStorageProvider.StoredObject stored = storageProvider.store(
                    file.getOriginalFilename(),
                    contentType,
                    bytes
            );

            MediaAsset asset = new MediaAsset();
            asset.setFileKey(stored.fileKey());
            asset.setOriginalName(file.getOriginalFilename());
            asset.setContentType(contentType != null ? contentType : "image/png");
            asset.setSizeBytes(stored.sizeBytes());
            asset.setStorageType(storageProvider.getStorageType());
            asset.setUrl(stored.url());
            mediaAssetMapper.insert(asset);
            return asset;
        } catch (IOException e) {
            throw new RuntimeException("读取上传图片失败", e);
        }
    }

    public Map<String, Object> listAssets(int page, int size) {
        Page<MediaAsset> pageParam = new Page<>(page, size);
        IPage<MediaAsset> result = mediaAssetMapper.selectPage(
                pageParam,
                new LambdaQueryWrapper<MediaAsset>().orderByDesc(MediaAsset::getCreatedAt)
        );
        Map<String, Object> resp = new HashMap<>();
        resp.put("items", result.getRecords());
        resp.put("total", result.getTotal());
        resp.put("pages", result.getPages());
        resp.put("current", result.getCurrent());
        resp.put("storageType", storageProvider.getStorageType());
        resp.put("publicBaseUrl", storageProvider.publicBaseUrl());
        if (storageProvider.fallbackReason() != null) {
            resp.put("storageWarning", storageProvider.fallbackReason());
        }
        return resp;
    }

    public void deleteAsset(Long id) {
        MediaAsset asset = mediaAssetMapper.selectById(id);
        if (asset == null) {
            throw new IllegalArgumentException("图片资源不存在");
        }
        storageProvider.delete(asset.getFileKey());
        mediaAssetMapper.deleteById(id);
    }
}
