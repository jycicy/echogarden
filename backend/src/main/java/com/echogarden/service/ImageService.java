package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.echogarden.entity.ArticleImage;
import com.echogarden.mapper.ArticleImageMapper;
import com.echogarden.storage.MediaStorageProvider;
import jakarta.annotation.PreDestroy;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.util.Timeout;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.URI;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 图片服务：下载 Notion 图片到图片存储（R2 或本地回退），替换 URL，清理孤儿图片。
 * 已加固：仅允许 HTTPS 公网地址（防 SSRF）、禁止重定向、连接/响应超时、10MB 字节上限与魔数校验。
 */
@Service
public class ImageService {

    private static final Logger log = LoggerFactory.getLogger(ImageService.class);
    private static final long MAX_REMOTE_IMAGE_BYTES = 10L * 1024 * 1024;
    private static final Pattern IMAGE_PATTERN = Pattern.compile("!\\[([^\\]]*)\\]\\(([^)]+)\\)");

    private final ArticleImageMapper articleImageMapper;
    private final CloseableHttpClient httpClient;
    private final MediaStorageProvider storageProvider;

    public ImageService(ArticleImageMapper articleImageMapper,
                        MediaStorageProvider storageProvider) {
        this.articleImageMapper = articleImageMapper;
        this.storageProvider = storageProvider;
        var connConfig = ConnectionConfig.custom()
                .setConnectTimeout(Timeout.ofSeconds(10))
                .setSocketTimeout(Timeout.ofSeconds(20))
                .build();
        var connManager = PoolingHttpClientConnectionManagerBuilder.create()
                .setDefaultConnectionConfig(connConfig)
                .setMaxConnTotal(20)
                .setMaxConnPerRoute(10)
                .build();
        var requestConfig = RequestConfig.custom()
                .setResponseTimeout(Timeout.ofSeconds(20))
                .setRedirectsEnabled(false)
                .build();
        this.httpClient = HttpClients.custom()
                .setConnectionManager(connManager)
                .setDefaultRequestConfig(requestConfig)
                .disableRedirectHandling()
                .build();
    }

    @PreDestroy
    public void close() {
        try {
            httpClient.close();
        } catch (IOException e) {
            log.debug("Failed to close ImageService httpClient: {}", e.getMessage());
        }
    }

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
                matcher.appendReplacement(sb, Matcher.quoteReplacement(matcher.group(0)));
            }
        }
        matcher.appendTail(sb);

        cleanOrphanImages(articleId, downloadedLocalNames);
        return sb.toString();
    }

    private String processImage(String remoteUrl, Long articleId) {
        try {
            ArticleImage existing = articleImageMapper.selectOne(
                    new LambdaQueryWrapper<ArticleImage>()
                            .eq(ArticleImage::getArticleId, articleId)
                            .eq(ArticleImage::getRemoteUrl, remoteUrl)
            );

            if (existing != null && existing.getLocalName() != null
                    && !existing.getLocalName().isBlank()) {
                return existing.getLocalName();
            }

            String localName = downloadImage(remoteUrl);
            if (localName == null) {
                return null;
            }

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

    private boolean isSafePublicHttpsUrl(String rawUrl) {
        try {
            URI uri = URI.create(rawUrl);
            if (!"https".equalsIgnoreCase(uri.getScheme())) {
                return false;
            }
            String host = uri.getHost();
            if (host == null || host.isBlank()) {
                return false;
            }
            InetAddress[] addresses = InetAddress.getAllByName(host);
            if (addresses.length == 0) {
                return false;
            }
            for (InetAddress addr : addresses) {
                if (addr.isAnyLocalAddress()
                        || addr.isLoopbackAddress()
                        || addr.isSiteLocalAddress()
                        || addr.isLinkLocalAddress()
                        || addr.isMulticastAddress()) {
                    return false;
                }
                byte[] ip = addr.getAddress();
                // Reject IPv6 Unique Local Addresses (fc00::/7)
                if (ip.length == 16 && (ip[0] & 0xFE) == 0xFC) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private byte[] readLimitedBytes(InputStream is, long maxBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        long total = 0;
        int n;
        while ((n = is.read(buf)) != -1) {
            total += n;
            if (total > maxBytes) {
                throw new IOException("Remote image exceeded max size of " + maxBytes + " bytes");
            }
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }

    private String downloadImage(String remoteUrl) {
        if (!isSafePublicHttpsUrl(remoteUrl)) {
            log.warn("Blocked unsafe remote image URL (SSRF guard): {}", remoteUrl);
            return null;
        }
        try {
            HttpGet httpGet = new HttpGet(remoteUrl);
            return httpClient.execute(httpGet, response -> {
                int statusCode = response.getCode();
                if (statusCode != 200 || response.getEntity() == null) {
                    log.warn("Image download failed with status {}: {}", statusCode, remoteUrl);
                    return null;
                }

                byte[] data;
                try (InputStream is = response.getEntity().getContent()) {
                    data = readLimitedBytes(is, MAX_REMOTE_IMAGE_BYTES);
                }

                MediaService.DetectedImage detected = MediaService.detectRasterImage(data);
                if (detected == null) {
                    log.warn("Rejected non-raster or disguised remote image: {}", remoteUrl);
                    return null;
                }

                MediaStorageProvider.StoredObject stored =
                        storageProvider.store("notion-image." + detected.ext(), detected.mimeType(), data);
                log.info("Downloaded image: {} -> {}", remoteUrl, stored.fileKey());
                return stored.fileKey();
            });
        } catch (Exception e) {
            log.error("Failed to download image {}: {}", remoteUrl, e.getMessage());
            return null;
        }
    }

    private void cleanOrphanImages(Long articleId, Set<String> currentLocalNames) {
        List<ArticleImage> allImages = articleImageMapper.selectList(
                new LambdaQueryWrapper<ArticleImage>()
                        .eq(ArticleImage::getArticleId, articleId)
        );

        for (ArticleImage img : allImages) {
            if (!currentLocalNames.contains(img.getLocalName())) {
                storageProvider.delete(img.getLocalName());
                log.info("Deleted orphan image: {}", img.getLocalName());
                articleImageMapper.deleteById(img.getId());
            }
        }
    }
}
