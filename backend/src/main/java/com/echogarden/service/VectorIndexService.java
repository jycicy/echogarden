package com.echogarden.service;

import com.echogarden.entity.Article;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 向量知识库索引服务（供本地写作和 Notion 导入共用，支持异步重建索引）
 */
@Service
public class VectorIndexService {

    private static final Logger log = LoggerFactory.getLogger(VectorIndexService.class);

    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;

    public VectorIndexService(VectorStore vectorStore, JdbcTemplate jdbcTemplate) {
        this.vectorStore = vectorStore;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Async
    public void rebuildArticleVectorAsync(Article article) {
        rebuildArticleVector(article);
    }

    public void rebuildArticleVector(Article article) {
        if (article == null || article.getId() == null) {
            return;
        }
        try {
            deleteArticleVector(article.getId());

            if (!Boolean.TRUE.equals(article.getIsPublished())) {
                return;
            }

            String content = article.getContentMd();
            if (content == null || content.trim().isEmpty()) {
                return;
            }

            TokenTextSplitter splitter = new TokenTextSplitter(600, 120, 5, 10000, true);
            Document doc = new Document(content, Map.of(
                    "article_id", article.getId(),
                    "title", article.getTitle() != null ? article.getTitle() : "",
                    "slug", article.getSlug() != null ? article.getSlug() : ""
            ));
            List<Document> chunks = splitter.apply(List.of(doc));

            if (!chunks.isEmpty()) {
                vectorStore.add(chunks);
                log.info("Vectorized {} chunks for article: {} (id={})", chunks.size(), article.getTitle(), article.getId());
            }
        } catch (Exception e) {
            log.error("Failed to update vector for article {} (id={}): {}", article.getTitle(), article.getId(), e.getMessage(), e);
        }
    }

    public void deleteArticleVector(Long articleId) {
        if (articleId == null) {
            return;
        }
        try {
            jdbcTemplate.update("DELETE FROM vector_store WHERE (metadata->>'article_id')::bigint = ?", articleId);
        } catch (Exception e) {
            log.error("Failed to delete vector for article ID {}: {}", articleId, e.getMessage());
        }
    }
}
