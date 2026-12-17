package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.echogarden.client.NotionClient;
import com.echogarden.entity.ArticleImage;
import com.echogarden.mapper.ArticleImageMapper;
import com.echogarden.storage.MediaStorageProvider;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 图片服务：下载 Notion 图片到图片存储（R2 或本地回退），替换 URL，清理孤儿图片
 */
@Service
public class ImageService {

    private static final Logger log = LoggerFactory.getLogger(ImageService.class);

    // 匹配 Markdown 图片语法: ![alt](url)
    private static final Pattern IMAGE_PATTERN = Pattern.compile("!\\[([^\\]]*)\\]\\(([^)]+)\\)");

    private final ArticleImageMapper articleImageMapper;
    private final CloseableHttpClient httpClient;
    private final MediaStorageProvider storageProvider;

    public ImageService(ArticleImageMapper articleImageMapper,
                        MediaStorageProvider storageProvider) {
        this.articleImageMapper = articleImageMapper;
        this.storageProvider = storageProvider;
        this.httpClient = HttpClients.createDefault();
    }

    /**
     * 处理 Markdown 中的所有图片：下载到本地，替换 URL，清理孤儿
     *
     * @param markdown  原始 Markdown 内容（含 Notion S3 URL）
     * @param articleId 文章 ID
     * @return 替换后的 Markdown（URL 指向图片存储的公开地址）
     */
    public String replaceImageUrls(String markdown, Long articleId) {
        if (markdown == null || markdown.isEmpty()) {
            return markdown;
        }

        Set<String> downloadedLocalNames = new HashSet<>();
        Matcher matcher = IMAGE_PATTERN.matcher(markdown);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String alt = matcher.group(1);
            String remoteUrl = matcher.group(2);

            // 跳过已经存入图片存储的图片（本地 /api/images/ 或 R2 公开域名）
            if (remoteUrl.contains("/api/images/")
                    || remoteUrl.startsWith(storageProvider.publicBaseUrl())) {
                downloadedLocalNames.add(remoteUrl.substring(remoteUrl.lastIndexOf('/') + 1));
                continue;
            }

            String localName = processImage(remoteUrl, articleId);
            if (localName != null) {
                downloadedLocalNames.add(localName);
                String storedUrl = storageProvider.urlFor(localName);
                matcher.appendReplacement(sb, Matcher.quoteReplacement("![" + alt + "](" + storedUrl + ")"));
            } else {
                // 下载失败，保留原始 URL
                matcher.appendReplacement(sb, Matcher.quoteReplacement(matcher.group(0)));
            }
        }
        matcher.appendTail(sb);

        // 清理孤儿图片
        cleanOrphanImages(articleId, downloadedLocalNames);

        return sb.toString();
    }

    /**
     * 处理单张图片：检查是否已下载，未下载则下载
     */
    private String processImage(String remoteUrl, Long articleId) {
        try {
            // 检查数据库是否已有记录
            ArticleImage existing = articleImageMapper.selectOne(
                    new LambdaQueryWrapper<ArticleImage>()
                            .eq(ArticleImage::getArticleId, articleId)
                            .eq(ArticleImage::getRemoteUrl, remoteUrl)
            );

            if (existing != null && existing.getLocalName() != null
                    && !existing.getLocalName().isBlank()) {
                // 已有存储记录，直接复用（R2/本地均以数据库记录为准）
                return existing.getLocalName();
            }

            // 下载图片
            String localName = downloadImage(remoteUrl);
            if (localName == null) {
                return null;
            }

            // 保存或更新记录
            if (existing != null) {
                existing.setLocalName(localName);
                articleImageMapper.updateById(existing);
            } else {
                ArticleImage record = new ArticleImage();
                record.setArticleId(articleId);
                record.setRemoteUrl(remoteUrl);
                record.setLocalName(localName);
                articleImageMapper.insert(record);
            }

            return localName;
        } catch (Exception e) {
            log.error("Failed to process image {}: {}", remoteUrl, e.getMessage());
            return null;
        }
    }

    /**
     * 下载图片并存入图片存储（R2 或本地回退），返回存储 fileKey
     */
    private String downloadImage(String remoteUrl) {
        try {
            HttpGet httpGet = new HttpGet(remoteUrl);
            return httpClient.execute(httpGet, response -> {
                int statusCode = response.getCode();
                if (statusCode != 200) {
                    log.warn("Image download failed with status {}: {}", statusCode, remoteUrl);
                    return null;
                }

                String contentType = response.getEntity().getContentType();
                String ext = guessExtension(contentType, remoteUrl);
                byte[] data;
                try (InputStream is = response.getEntity().getContent()) {
                    data = is.readAllBytes();
                }
                MediaStorageProvider.StoredObject stored =
                        storageProvider.store("notion-image" + ext, contentType, data);
                log.info("Downloaded image: {} -> {}", remoteUrl, stored.fileKey());
                return stored.fileKey();
            });
        } catch (Exception e) {
            log.error("Failed to download image {}: {}", remoteUrl, e.getMessage());
            return null;
        }
    }

    /**
     * 清理孤儿图片：删除该文章不再引用的图片
     */
    private void cleanOrphanImages(Long articleId, Set<String> currentLocalNames) {
        List<ArticleImage> allImages = articleImageMapper.selectList(
                new LambdaQueryWrapper<ArticleImage>()
                        .eq(ArticleImage::getArticleId, articleId)
        );

        for (ArticleImage img : allImages) {
            if (!currentLocalNames.contains(img.getLocalName())) {
                // 删除存储中的图片（R2 对象或本地文件）
                storageProvider.delete(img.getLocalName());
                log.info("Deleted orphan image: {}", img.getLocalName());
                // 删除数据库记录
                articleImageMapper.deleteById(img.getId());
            }
        }
    }

    /**
     * 从 Content-Type 或 URL 推断图片扩展名
     */
    private String guessExtension(String contentType, String url) {
        if (contentType != null) {
            if (contentType.contains("png")) return ".png";
            if (contentType.contains("jpeg") || contentType.contains("jpg")) return ".jpg";
            if (contentType.contains("gif")) return ".gif";
            if (contentType.contains("webp")) return ".webp";
            if (contentType.contains("svg")) return ".svg";
        }
        // 从 URL 推断
        String lower = url.toLowerCase().split("\\?")[0];
        if (lower.endsWith(".png")) return ".png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return ".jpg";
        if (lower.endsWith(".gif")) return ".gif";
        if (lower.endsWith(".webp")) return ".webp";
        if (lower.endsWith(".svg")) return ".svg";
        return ".jpg"; // 默认
    }

}
