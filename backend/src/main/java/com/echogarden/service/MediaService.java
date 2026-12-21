package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echogarden.entity.MediaAsset;
import com.echogarden.mapper.MediaAssetMapper;
import com.echogarden.storage.MediaStorageProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class MediaService {

    private static final Logger log = LoggerFactory.getLogger(MediaService.class);
    private static final long MAX_IMAGE_BYTES = 10L * 1024 * 1024;
    private static final int MAX_PAGE = 10_000;
    private static final int MAX_SIZE = 100;

    private static final Pattern MD_IMAGE_PATTERN = Pattern.compile("!\\[[^\\]]*\\]\\(<?([^)\\s>]+)>?(?:\\s+[\"'][^\"']*[\"'])?\\)");
    private static final Pattern HTML_IMG_PATTERN = Pattern.compile("<img[^>]+src=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);
    private static final Pattern JSON_URL_PATTERN = Pattern.compile("(https?://[^\\s\"'<>\\\\)]+|/api/images/[^\\s\"'<>\\\\)]+)");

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
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            throw new IllegalArgumentException("仅支持上传 PNG/JPG/GIF/WebP 图片文件");
        }

        try {
            byte[] bytes = file.getBytes();
            DetectedImage detected = detectRasterImage(bytes);
            if (detected == null) {
                throw new IllegalArgumentException("文件内容不是受支持的图片格式（仅支持 PNG、JPG、GIF、WebP）");
            }

            String originalName = file.getOriginalFilename();
            if (originalName != null && originalName.length() > 255) {
                originalName = originalName.substring(0, 255);
            }

            MediaStorageProvider.StoredObject stored = storageProvider.store(
                    "upload." + detected.ext(),
                    detected.mimeType(),
                    bytes
            );

            MediaAsset asset = new MediaAsset();
            asset.setFileKey(stored.fileKey());
            asset.setOriginalName(originalName);
            asset.setContentType(detected.mimeType());
            asset.setSizeBytes(stored.sizeBytes());
            asset.setStorageType(storageProvider.getStorageType());
            asset.setUrl(stored.url());
            try {
                mediaAssetMapper.insert(asset);
            } catch (RuntimeException dbEx) {
                storageProvider.delete(stored.fileKey());
                throw dbEx;
            }
            return asset;
        } catch (IOException e) {
            throw new RuntimeException("读取上传图片失败", e);
        }
    }

    public Map<String, Object> listAssets(int page, int size) {
        int safePage = Math.max(1, Math.min(page, MAX_PAGE));
        int safeSize = Math.max(1, Math.min(size, MAX_SIZE));
        Page<MediaAsset> pageParam = new Page<>(safePage, safeSize);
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

    @Transactional
    public void deleteAsset(Long id) {
        MediaAsset asset = mediaAssetMapper.selectById(id);
        if (asset == null) {
            throw new IllegalArgumentException("图片资源不存在");
        }
        int deleted = mediaAssetMapper.deleteById(id);
        if (deleted > 0) {
            storageProvider.delete(asset.getFileKey());
        }
    }

    /**
     * Extract candidate image URLs from an article's cover, Markdown body, and legacy Notion JSON body.
     */
    public static Set<String> extractImageUrls(String coverImage, String contentMd, String contentJson) {
        Set<String> urls = new LinkedHashSet<>();
        if (coverImage != null && !coverImage.isBlank()) {
            urls.add(coverImage.trim());
        }
        if (contentMd != null && !contentMd.isBlank()) {
            Matcher mdMatcher = MD_IMAGE_PATTERN.matcher(contentMd);
            while (mdMatcher.find()) {
                String u = mdMatcher.group(1);
                if (u != null && !u.isBlank()) {
                    urls.add(u.trim());
                }
            }
            Matcher htmlMatcher = HTML_IMG_PATTERN.matcher(contentMd);
            while (htmlMatcher.find()) {
                String u = htmlMatcher.group(1);
                if (u != null && !u.isBlank()) {
                    urls.add(u.trim());
                }
            }
        }
        if (contentJson != null && !contentJson.isBlank()) {
            Matcher jsonMatcher = JSON_URL_PATTERN.matcher(contentJson);
            while (jsonMatcher.find()) {
                String u = jsonMatcher.group(1);
                if (u != null && !u.isBlank()) {
                    urls.add(u.trim());
                }
            }
        }
        return urls;
    }

    /**
     * Derive a safe object file key (last path segment) from an image URL, stripping query/hash.
     */
    public static String extractFileKeyFromUrl(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        String clean = url.trim();
        int qIdx = clean.indexOf('?');
        if (qIdx >= 0) clean = clean.substring(0, qIdx);
        int hIdx = clean.indexOf('#');
        if (hIdx >= 0) clean = clean.substring(0, hIdx);
        int slashIdx = clean.lastIndexOf('/');
        String segment = slashIdx >= 0 ? clean.substring(slashIdx + 1) : clean;
        if (segment.isBlank() || segment.contains("..") || segment.contains("/") || segment.contains("\\")) {
            return null;
        }
        return segment;
    }

    /**
     * Remove unreferenced images belonging to a deleted article from both media_asset and
     * the active storage provider (Cloudflare R2 or local disk). Object-store deletions are
     * deferred until after the DB transaction commits when synchronization is active.
     */
    @Transactional
    public int deleteOrphanedArticleImages(Long deletedArticleId, String coverImage, String contentMd, String contentJson) {
        Set<String> candidateUrls = extractImageUrls(coverImage, contentMd, contentJson);
        if (candidateUrls.isEmpty()) {
            return 0;
        }

        Set<String> candidateKeys = new LinkedHashSet<>();
        for (String u : candidateUrls) {
            String key = extractFileKeyFromUrl(u);
            if (key != null) {
                candidateKeys.add(key);
            }
        }

        LambdaQueryWrapper<MediaAsset> query = new LambdaQueryWrapper<>();
        if (!candidateKeys.isEmpty()) {
            query.in(MediaAsset::getUrl, candidateUrls).or().in(MediaAsset::getFileKey, candidateKeys);
        } else {
            query.in(MediaAsset::getUrl, candidateUrls);
        }
        List<MediaAsset> matchedAssets = mediaAssetMapper.selectList(query);

        record Candidate(Long assetId, String url, String fileKey) {}
        Map<String, Candidate> byFileKey = new LinkedHashMap<>();

        if (matchedAssets != null) {
            for (MediaAsset asset : matchedAssets) {
                if (asset.getFileKey() != null && !asset.getFileKey().isBlank()) {
                    String safeUrl = asset.getUrl() != null ? asset.getUrl() : storageProvider.urlFor(asset.getFileKey());
                    byFileKey.putIfAbsent(asset.getFileKey(), new Candidate(asset.getId(), safeUrl, asset.getFileKey()));
                }
            }
        }

        // Also catch objects hosted directly on our R2 public base URL or /api/images/ even if missing from media_asset
        String publicBase = storageProvider.publicBaseUrl();
        String normalizedBase = (publicBase != null && !publicBase.isBlank())
                ? (publicBase.endsWith("/") ? publicBase : publicBase + "/")
                : null;
        for (String u : candidateUrls) {
            boolean ownedUrl = (normalizedBase != null && u.startsWith(normalizedBase)) || u.startsWith("/api/images/");
            if (!ownedUrl) continue;
            String key = extractFileKeyFromUrl(u);
            if (key != null) {
                byFileKey.putIfAbsent(key, new Candidate(null, u, key));
            }
        }

        if (byFileKey.isEmpty()) {
            return 0;
        }

        List<String> keysToDelete = new ArrayList<>();
        for (Candidate c : byFileKey.values()) {
            long refs = mediaAssetMapper.countExternalReferences(deletedArticleId, c.url(), c.fileKey());
            if (refs > 0) {
                log.info("Keeping shared image {} (referenced {} time(s) outside deleted article {})", c.fileKey(), refs, deletedArticleId);
                continue;
            }
            if (c.assetId() != null) {
                mediaAssetMapper.deleteById(c.assetId());
            }
            keysToDelete.add(c.fileKey());
        }

        if (keysToDelete.isEmpty()) {
            return 0;
        }

        Runnable deleteFromStorage = () -> {
            for (String key : keysToDelete) {
                storageProvider.delete(key);
            }
            log.info("Deleted {} orphaned image(s) from {} storage for article {}", keysToDelete.size(), storageProvider.getStorageType(), deletedArticleId);
        };

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    deleteFromStorage.run();
                }
            });
        } else {
            deleteFromStorage.run();
        }
        return keysToDelete.size();
    }

    /**
     * Validate raster image magic bytes to block disguised HTML/SVG/JS stored XSS.
     */
    public static DetectedImage detectRasterImage(byte[] data) {
        if (data == null || data.length < 12) {
            return null;
        }
        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if ((data[0] & 0xFF) == 0x89 && data[1] == 0x50 && data[2] == 0x4E && data[3] == 0x47
                && data[4] == 0x0D && data[5] == 0x0A && data[6] == 0x1A && data[7] == 0x0A) {
            return new DetectedImage("png", "image/png");
        }
        // JPEG: FF D8 FF
        if ((data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8 && (data[2] & 0xFF) == 0xFF) {
            return new DetectedImage("jpg", "image/jpeg");
        }
        // GIF: GIF87a / GIF89a
        if (data[0] == 'G' && data[1] == 'I' && data[2] == 'F' && data[3] == '8'
                && (data[4] == '7' || data[4] == '9') && data[5] == 'a') {
            return new DetectedImage("gif", "image/gif");
        }
        // WebP: RIFF....WEBP
        if (data[0] == 'R' && data[1] == 'I' && data[2] == 'F' && data[3] == 'F'
                && data[8] == 'W' && data[9] == 'E' && data[10] == 'B' && data[11] == 'P') {
            return new DetectedImage("webp", "image/webp");
        }
        return null;
    }

    public record DetectedImage(String ext, String mimeType) {
    }
}
