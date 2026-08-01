package com.echogarden.service;

import com.echogarden.client.NotionClient;
import com.echogarden.entity.Article;
import com.echogarden.mapper.ArticleMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Notion 同步服务
 */
@Service
public class NotionSyncService {

    private static final Logger log = LoggerFactory.getLogger(NotionSyncService.class);

    private final NotionClient notionClient;
    private final ArticleMapper articleMapper;
    private final ImageService imageService;
    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${notion.database-id:}")
    private String databaseId;

    public NotionSyncService(NotionClient notionClient, ArticleMapper articleMapper, ImageService imageService,
                             VectorStore vectorStore, JdbcTemplate jdbcTemplate) {
        this.notionClient = notionClient;
        this.articleMapper = articleMapper;
        this.imageService = imageService;
        this.vectorStore = vectorStore;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 执行同步
     */
    @Transactional
    public Map<String, Object> sync() {
        return sync(false);
    }

    /**
     * 执行同步（支持强制刷新）
     */
    @Transactional
    public Map<String, Object> sync(boolean force) {
        if (databaseId == null || databaseId.isEmpty()) {
            throw new IllegalStateException("Notion database ID is not configured");
        }

        log.info("Starting Notion sync for database: {}, force={}", databaseId, force);

        int created = 0;
        int updated = 0;
        int skipped = 0;
        String startCursor = null;
        Set<String> syncedNotionIds = new HashSet<>();

        do {
            JsonNode response = notionClient.queryDatabase(databaseId, startCursor);
            ArrayNode results = (ArrayNode) response.get("results");

            for (JsonNode page : results) {
                try {
                    String notionId = page.path("id").asText();
                    syncedNotionIds.add(notionId);

                    SyncResult result = syncPage(page, force);
                    switch (result) {
                        case CREATED -> created++;
                        case UPDATED -> updated++;
                        case SKIPPED -> skipped++;
                    }
                } catch (Exception e) {
                    log.error("Failed to sync page {}: {}", page.path("id").asText("unknown"), e.getMessage(), e);
                }
            }

            boolean hasMore = response.get("has_more").asBoolean();
            startCursor = hasMore ? response.get("next_cursor").asText() : null;

        } while (startCursor != null);

        // 清理已在 Notion 库中删除的本地文章与向量
        int deleted = 0;
        List<Article> localArticles = articleMapper.selectList(new QueryWrapper<Article>());
        for (Article localArticle : localArticles) {
            if (!syncedNotionIds.contains(localArticle.getNotionId())) {
                log.info("Deleting local article no longer in Notion database: {}", localArticle.getTitle());
                // 清理向量数据
                try {
                    jdbcTemplate.update("DELETE FROM vector_store WHERE (metadata->>'article_id')::bigint = ?", localArticle.getId());
                } catch (Exception e) {
                    log.error("Failed to delete vector for article ID: {}", localArticle.getId(), e);
                }
                // 删除文章图片由外键 CASCADE 级联删除，只用删除 article 主表
                articleMapper.deleteById(localArticle.getId());
                deleted++;
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("created", created);
        result.put("updated", updated);
        result.put("skipped", skipped);
        result.put("deleted", deleted);
        result.put("total", created + updated + skipped);

        log.info("Sync completed: created={}, updated={}, skipped={}, deleted={}", created, updated, skipped, deleted);
        return result;
    }

    /**
     * 同步单个页面（支持强制刷新）
     */
    private SyncResult syncPage(JsonNode page, boolean force) {
        String notionId = page.path("id").asText();
        JsonNode properties = page.get("properties");

        if (properties == null) {
            log.warn("Page {} has no properties, skipping", notionId);
            return SyncResult.SKIPPED;
        }

        // 提取字段
        String title = extractRichText(properties.get("Tittle"));
        String slug = extractRichText(properties.get("Slug"));
        String summary = extractRichText(properties.get("Summary"));
        boolean isPublished = extractCheckbox(properties.get("Is_Published"));
        String[] tags = extractMultiSelect(properties.get("Tags"));

        // 时间
        String notionCreated = page.path("created_time").asText(LocalDateTime.now().toString());
        String notionUpdated = page.path("last_edited_time").asText(LocalDateTime.now().toString());

        // 检查是否已存在
        Article existing = articleMapper.selectOne(
                new LambdaQueryWrapper<Article>().eq(Article::getNotionId, notionId));

        if (existing != null) {
            // 非强制模式下，检查是否需要更新
            if (!force) {
                OffsetDateTime remoteUpdated = parseOffsetDateTime(notionUpdated);
                boolean contentMissing = existing.getContentMd() == null || existing.getContentMd().isEmpty()
                        || existing.getContentJson() == null || existing.getContentJson().isEmpty();
                if (!contentMissing && existing.getUpdatedAt() != null && !remoteUpdated.isAfter(existing.getNotionUpdated())) {
                    return SyncResult.SKIPPED;
                }
            }

            existing.setTitle(title);
            existing.setSlug(slug);
            existing.setSummary(summary);
            existing.setIsPublished(isPublished);
            existing.setTags(tags);
            existing.setNotionUpdated(parseOffsetDateTime(notionUpdated));
            String rawMd = fetchPageMarkdown(notionId);
            String localMd = imageService.replaceImageUrls(rawMd, existing.getId());
            existing.setContentMd(localMd);
            
            // 获取并保存原始 JSON 块数据，并替换其中的图片 URL
            String rawJson = fetchPageBlocksJson(notionId);
            String localJson = localizeJsonImageUrls(rawJson, existing.getId());
            existing.setContentJson(localJson);
            
            articleMapper.updateById(existing);

            // 同步更新向量库
            updateArticleVector(existing);

            return SyncResult.UPDATED;
        }

        // 创建新文章
        Article article = new Article();
        article.setNotionId(notionId);
        article.setTitle(title);
        article.setSlug(slug != null && !slug.isEmpty() ? slug : generateSlug(title));
        article.setSummary(summary);
        article.setIsPublished(isPublished);
        article.setTags(tags);
        article.setNotionCreated(parseOffsetDateTime(notionCreated));
        article.setNotionUpdated(parseOffsetDateTime(notionUpdated));
        // 先插入拿到 ID，再处理图片
        String rawMd = fetchPageMarkdown(notionId);
        article.setContentMd(rawMd);
        
        // 获取并保存原始 JSON 块数据
        String rawJson = fetchPageBlocksJson(notionId);
        article.setContentJson(rawJson);
        
        articleMapper.insert(article);
        // 下载图片并替换 URL
        String localMd = imageService.replaceImageUrls(rawMd, article.getId());
        if (!localMd.equals(rawMd)) {
            article.setContentMd(localMd);
        }
        
        // 将 JSON 中的图片也进行替换本地化，并持久化
        String localJson = localizeJsonImageUrls(rawJson, article.getId());
        article.setContentJson(localJson);
        
        articleMapper.updateById(article);

        // 同步导入向量库
        updateArticleVector(article);

        return SyncResult.CREATED;
    }

    /**
     * 更新或导入文章的向量嵌入
     */
    private void updateArticleVector(Article article) {
        try {
            // 1. 清除已有向量
            jdbcTemplate.update("DELETE FROM vector_store WHERE (metadata->>'article_id')::bigint = ?", article.getId());
            log.info("Cleared old vector chunks for article: {}", article.getTitle());

            // 如果文章未发布，则不进行向量化
            if (article.getIsPublished() == null || !article.getIsPublished()) {
                return;
            }

            String content = article.getContentMd();
            if (content == null || content.trim().isEmpty()) {
                return;
            }

            // 2. 将文章分段（Chunks）
            TokenTextSplitter splitter = new TokenTextSplitter(600, 120, 5, 10000, true);
            Document doc = new Document(content, Map.of(
                    "article_id", article.getId(),
                    "title", article.getTitle(),
                    "slug", article.getSlug()
            ));
            List<Document> chunks = splitter.apply(List.of(doc));

            if (!chunks.isEmpty()) {
                // 3. 将 Chunks 写入向量表
                vectorStore.add(chunks);
                log.info("Successfully vectorized and imported {} chunks for article: {}", chunks.size(), article.getTitle());
            }
        } catch (Exception e) {
            log.error("Failed to update vector for article {}: {}", article.getTitle(), e.getMessage(), e);
        }
    }

    /**
     * 拉取页面所有 block 并转为 markdown
     */
    private String fetchPageMarkdown(String pageId) {
        try {
            StringBuilder md = new StringBuilder();
            String cursor = null;

            do {
                JsonNode response = notionClient.getPageContent(pageId, cursor);
                ArrayNode blocks = (ArrayNode) response.get("results");

                for (JsonNode block : blocks) {
                    appendBlockAsMarkdown(md, block, 0);
                }

                boolean hasMore = response.get("has_more").asBoolean();
                cursor = hasMore ? response.get("next_cursor").asText() : null;

            } while (cursor != null);

            return md.toString().trim();
        } catch (Exception e) {
            log.warn("Failed to fetch page content for {}: {}", pageId, e.getMessage());
            return "";
        }
    }

    /**
     * 拉取页面所有 block 并转为嵌套 JSON 字符串树
     */
    private String fetchPageBlocksJson(String pageId) {
        try {
            ArrayNode allBlocks = objectMapper.createArrayNode();
            fetchAndAppendBlocks(pageId, allBlocks);
            return objectMapper.writeValueAsString(allBlocks);
        } catch (Exception e) {
            log.warn("Failed to fetch blocks JSON for {}: {}", pageId, e.getMessage());
            return "[]";
        }
    }

    private void fetchAndAppendBlocks(String parentId, ArrayNode targetArray) throws Exception {
        String cursor = null;
        do {
            JsonNode response = notionClient.getPageContent(parentId, cursor);
            ArrayNode blocks = (ArrayNode) response.get("results");
            for (JsonNode block : blocks) {
                ObjectNode blockNode = (ObjectNode) block.deepCopy();
                if (blockNode.has("has_children") && blockNode.get("has_children").asBoolean()) {
                    ArrayNode childrenArray = objectMapper.createArrayNode();
                    fetchAndAppendBlocks(blockNode.get("id").asText(), childrenArray);
                    blockNode.set("children", childrenArray);
                }
                targetArray.add(blockNode);
            }
            boolean hasMore = response.path("has_more").asBoolean(false);
            cursor = hasMore ? response.path("next_cursor").asText(null) : null;
        } while (cursor != null);
    }

    private String localizeJsonImageUrls(String json, Long articleId) {
        if (json == null || json.isEmpty()) return json;
        try {
            List<Map<String, Object>> mappings = jdbcTemplate.queryForList(
                "SELECT remote_url, local_name FROM article_images WHERE article_id = ?", articleId);
            
            if (mappings.isEmpty()) return json;
            
            // Build a map of base remote URL to local path
            Map<String, String> basePathToLocalPath = new HashMap<>();
            for (Map<String, Object> mapping : mappings) {
                String remoteUrl = (String) mapping.get("remote_url");
                String localName = (String) mapping.get("local_name");
                if (remoteUrl != null && localName != null) {
                    String baseRemoteUrl = getBaseUrl(remoteUrl);
                    basePathToLocalPath.put(baseRemoteUrl, "/api/images/" + localName);
                }
            }
            
            // Parse the JSON string to a mutable tree
            JsonNode rootNode = objectMapper.readTree(json);
            localizeJsonNodeUrls(rootNode, basePathToLocalPath);
            
            // Serialize back to string
            return objectMapper.writeValueAsString(rootNode);
        } catch (Exception e) {
            log.warn("Failed to localize JSON image URLs for article {}: {}", articleId, e.getMessage());
            return json;
        }
    }
    
    private void localizeJsonNodeUrls(JsonNode node, Map<String, String> basePathToLocalPath) {
        if (node.isObject()) {
            ObjectNode objNode = (ObjectNode) node;
            Iterator<Map.Entry<String, JsonNode>> fields = objNode.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                String key = field.getKey();
                JsonNode val = field.getValue();
                
                if (val.isTextual() && "url".equals(key)) {
                    String url = val.asText();
                    String baseUrl = getBaseUrl(url);
                    if (basePathToLocalPath.containsKey(baseUrl)) {
                        objNode.put(key, basePathToLocalPath.get(baseUrl));
                    }
                } else {
                    localizeJsonNodeUrls(val, basePathToLocalPath);
                }
            }
        } else if (node.isArray()) {
            for (JsonNode child : node) {
                localizeJsonNodeUrls(child, basePathToLocalPath);
            }
        }
    }
    
    private String getBaseUrl(String url) {
        if (url == null) return "";
        int queryIndex = url.indexOf('?');
        if (queryIndex != -1) {
            return url.substring(0, queryIndex);
        }
        return url;
    }

    /**
     * 递归将 Notion block 转为 markdown
     */
    private void appendBlockAsMarkdown(StringBuilder md, JsonNode block, int indent) {
        String type = block.get("type").asText("");
        JsonNode blockData = block.get(type);
        if (blockData == null) return;

        String indentStr = "  ".repeat(indent);

        switch (type) {
            case "paragraph" -> {
                String text = extractRichTextFromBlock(blockData);
                if (text.isEmpty()) {
                    md.append("&nbsp;\n\n");
                } else {
                    md.append(indentStr).append(text).append("\n\n");
                }
            }
            case "heading_1" -> md.append("# ").append(extractRichTextFromBlock(blockData)).append("\n\n");
            case "heading_2" -> md.append("## ").append(extractRichTextFromBlock(blockData)).append("\n\n");
            case "heading_3" -> md.append("### ").append(extractRichTextFromBlock(blockData)).append("\n\n");
            case "bulleted_list_item" -> {
                md.append(indentStr).append("- ").append(extractRichTextFromBlock(blockData)).append("\n");
                appendChildren(md, block, indent + 1);
            }
            case "numbered_list_item" -> {
                md.append(indentStr).append("1. ").append(extractRichTextFromBlock(blockData)).append("\n");
                appendChildren(md, block, indent + 1);
            }
            case "to_do" -> {
                boolean checked = blockData.get("checked").asBoolean(false);
                md.append(indentStr).append(checked ? "- [x] " : "- [ ] ")
                  .append(extractRichTextFromBlock(blockData)).append("\n");
            }
            case "toggle" -> {
                md.append(indentStr).append("<details><summary>")
                  .append(extractRichTextFromBlock(blockData)).append("</summary>\n\n");
                appendChildren(md, block, indent);
                md.append(indentStr).append("</details>\n\n");
            }
            case "code" -> {
                String lang = blockData.has("language") ? blockData.get("language").asText("") : "";
                md.append("```").append(lang).append("\n");
                md.append(extractRichTextFromBlock(blockData)).append("\n");
                md.append("```\n\n");
            }
            case "quote" -> {
                String[] lines = extractRichTextFromBlock(blockData).split("\n");
                for (String line : lines) {
                    md.append("> ").append(line).append("\n");
                }
                md.append("\n");
            }
            case "callout" -> {
                md.append(indentStr).append("> **💡 ");
                md.append(extractRichTextFromBlock(blockData));
                md.append("**\n\n");
            }
            case "divider" -> md.append("---\n\n");
            case "image" -> {
                String url = extractFileUrl(blockData);
                String caption = blockData.has("caption") ? extractRichTextFromArray(blockData.get("caption")) : "";
                md.append("![").append(caption).append("](").append(url).append(")\n\n");
            }
            case "bookmark" -> {
                String url = blockData.get("url").asText("");
                md.append("[").append(url).append("](").append(url).append(")\n\n");
            }
            case "embed" -> {
                String url = blockData.get("url").asText("");
                md.append("[嵌入: ").append(url).append("](").append(url).append(")\n\n");
            }
            case "table_of_contents" -> { /* skip */ }
            case "child_page" -> {
                String childTitle = blockData.get("title").asText("");
                md.append("### ").append(childTitle).append("\n\n");
            }
            default -> {
                // 尝试提取富文本
                if (blockData.has("rich_text")) {
                    md.append(indentStr).append(extractRichTextFromBlock(blockData)).append("\n\n");
                }
            }
        }
    }

    private void appendChildren(StringBuilder md, JsonNode block, int indent) {
        if (!block.has("has_children") || !block.get("has_children").asBoolean()) return;
        try {
            JsonNode childResponse = notionClient.getPageContent(block.get("id").asText(), null);
            ArrayNode children = (ArrayNode) childResponse.get("results");
            for (JsonNode child : children) {
                appendBlockAsMarkdown(md, child, indent);
            }
        } catch (Exception e) {
            log.warn("Failed to fetch children for block {}: {}", block.get("id").asText(), e.getMessage());
        }
    }

    private String extractRichTextFromBlock(JsonNode blockData) {
        if (!blockData.has("rich_text")) return "";
        return extractRichTextFromArray(blockData.get("rich_text"));
    }

    private String extractRichTextFromArray(JsonNode richTextArray) {
        if (richTextArray == null || !richTextArray.isArray() || richTextArray.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (JsonNode text : richTextArray) {
            String content = text.get("plain_text").asText("");
            JsonNode annotations = text.get("annotations");
            if (annotations != null) {
                if (annotations.get("bold").asBoolean()) content = "**" + content + "**";
                if (annotations.get("italic").asBoolean()) content = "*" + content + "*";
                if (annotations.get("strikethrough").asBoolean()) content = "~~" + content + "~~";
                if (annotations.get("code").asBoolean()) content = "`" + content + "`";
            }
            if (text.has("href") && !text.get("href").isNull()) {
                content = "[" + content + "](" + text.get("href").asText() + ")";
            }
            sb.append(content);
        }
        return sb.toString();
    }

    private String extractFileUrl(JsonNode blockData) {
        if (!blockData.has("type")) return "";
        String fileType = blockData.get("type").asText("");
        if ("external".equals(fileType)) {
            return blockData.get("external").get("url").asText("");
        } else if ("file".equals(fileType)) {
            return blockData.get("file").get("url").asText("");
        }
        return "";
    }

    /**
     * 提取富文本或标题
     */
    private String extractRichText(JsonNode property) {
        if (property == null || property.isNull()) return "";

        String type = property.get("type").asText("");

        // 标题类型
        if ("title".equals(type)) {
            JsonNode title = property.get("title");
            if (title == null || !title.isArray() || title.isEmpty()) return "";

            StringBuilder sb = new StringBuilder();
            for (JsonNode text : title) {
                sb.append(text.get("plain_text").asText());
            }
            return sb.toString().trim();
        }

        // 富文本类型
        JsonNode richText = property.get("rich_text");
        if (richText == null || !richText.isArray() || richText.isEmpty()) return "";

        StringBuilder sb = new StringBuilder();
        for (JsonNode text : richText) {
            sb.append(text.get("plain_text").asText());
        }
        return sb.toString().trim();
    }

    /**
     * 提取复选框
     */
    private boolean extractCheckbox(JsonNode property) {
        if (property == null || property.isNull()) return false;
        return property.get("checkbox").asBoolean(false);
    }

    /**
     * 提取多选
     */
    private String[] extractMultiSelect(JsonNode property) {
        if (property == null || property.isNull()) return new String[0];

        JsonNode multiSelect = property.get("multi_select");
        if (multiSelect == null || !multiSelect.isArray()) return new String[0];

        String[] tags = new String[multiSelect.size()];
        for (int i = 0; i < multiSelect.size(); i++) {
            tags[i] = multiSelect.get(i).get("name").asText();
        }
        return tags;
    }

    /**
     * 解析时间
     */
    private OffsetDateTime parseOffsetDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isEmpty()) return OffsetDateTime.now();
        try {
            return OffsetDateTime.parse(dateTimeStr);
        } catch (Exception e) {
            try {
                return ZonedDateTime.parse(dateTimeStr).toOffsetDateTime();
            } catch (Exception e2) {
                return OffsetDateTime.now();
            }
        }
    }

    /**
     * 生成 slug
     */
    private String generateSlug(String title) {
        if (title == null || title.isEmpty()) return UUID.randomUUID().toString().substring(0, 8);
        return title.toLowerCase()
                .replaceAll("[^a-z0-9\\u4e00-\\u9fa5]", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }

    private enum SyncResult {
        CREATED, UPDATED, SKIPPED
    }
}
