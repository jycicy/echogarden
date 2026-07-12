package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.echogarden.client.NotionClient;
import com.echogarden.entity.ArticleImage;
import com.echogarden.mapper.ArticleImageMapper;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 图片服务：下载 Notion 图片到本地，替换 URL，清理孤儿图片
 */
@Service
public class ImageService {

    private static final Logger log = LoggerFactory.getLogger(ImageService.class);

    // 匹配 Markdown 图片语法: ![alt](url)
    private static final Pattern IMAGE_PATTERN = Pattern.compile("!\\[([^\\]]*)\\]\\(([^)]+)\\)");

    private final ArticleImageMapper articleImageMapper;
    private final CloseableHttpClient httpClient;
    private final Path imageDir;

    public ImageService(
            ArticleImageMapper articleImageMapper,
            @Value("${storage.image-path:./static/images/}") String imagePath
    ) throws IOException {
        this.articleImageMapper = articleImageMapper;
        this.httpClient = HttpClients.createDefault();
        this.imageDir = Paths.get(imagePath).toAbsolutePath().normalize();
        Files.createDirectories(this.imageDir);
    }

    /**
     * 处理 Markdown 中的所有图片：下载到本地，替换 URL，清理孤儿
     *
     * @param markdown  原始 Markdown 内容（含 Notion S3 URL）
     * @param articleId 文章 ID
     * @return 替换后的 Markdown（URL 指向本地）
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

            // 跳过已经是本地路径的图片
            if (remoteUrl.contains("/api/images/")) {
                downloadedLocalNames.add(remoteUrl.substring(remoteUrl.lastIndexOf('/') + 1));
                continue;
            }

            String localName = processImage(remoteUrl, articleId);
            if (localName != null) {
                downloadedLocalNames.add(localName);
                String localPath = "/api/images/" + localName;
                matcher.appendReplacement(sb, Matcher.quoteReplacement("![" + alt + "](" + localPath + ")"));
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

            if (existing != null) {
                // 检查本地文件是否存在
                if (Files.exists(imageDir.resolve(existing.getLocalName()))) {
                    return existing.getLocalName();
                }
                // 文件丢失，重新下载
                log.warn("Image file missing, re-downloading: {}", existing.getLocalName());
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
     * 下载图片到本地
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

                // 推断扩展名
                String ext = guessExtension(response.getEntity().getContentType(), remoteUrl);

                // 计算 hash 文件名
                String hash = sha256(remoteUrl).substring(0, 16);
                String localName = hash + ext;

                // 检查文件是否已存在
                Path target = imageDir.resolve(localName);
                if (Files.exists(target)) {
                    return localName;
                }

                // 下载写入
                try (InputStream is = response.getEntity().getContent()) {
                    Files.copy(is, target);
                }

                log.info("Downloaded image: {} -> {}", remoteUrl, localName);
                return localName;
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
                // 删除本地文件
                try {
                    Files.deleteIfExists(imageDir.resolve(img.getLocalName()));
                    log.info("Deleted orphan image: {}", img.getLocalName());
                } catch (IOException e) {
                    log.warn("Failed to delete orphan image {}: {}", img.getLocalName(), e.getMessage());
                }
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

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return String.valueOf(input.hashCode());
        }
    }
}
