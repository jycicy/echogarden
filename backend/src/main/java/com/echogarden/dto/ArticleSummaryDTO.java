package com.echogarden.dto;

import com.echogarden.entity.Article;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class ArticleSummaryDTO {
    private Long id;
    private String title;
    private String slug;
    private String summary;
    private String coverImage;
    private String channel;
    private String[] tags;
    private Integer viewCount;
    private Integer likesCount;
    private Integer commentCount;
    private Boolean isPublished;
    private Boolean isPinned;
    private String status;
    private String source;
    private Integer wordCount;
    private Integer readingTime;
    private OffsetDateTime publishedAt;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public static ArticleSummaryDTO from(Article article) {
        ArticleSummaryDTO dto = new ArticleSummaryDTO();
        dto.setId(article.getId());
        dto.setTitle(article.getTitle());
        dto.setSlug(article.getSlug());
        dto.setSummary(article.getSummary());
        dto.setCoverImage(article.getCoverImage());
        dto.setChannel(article.getChannel() != null ? article.getChannel() : "dev");
        dto.setTags(article.getTags());
        dto.setViewCount(article.getViewCount() != null ? article.getViewCount() : 0);
        dto.setLikesCount(article.getLikesCount() != null ? article.getLikesCount() : 0);
        dto.setCommentCount(0);
        dto.setIsPublished(Boolean.TRUE.equals(article.getIsPublished()));
        dto.setIsPinned(Boolean.TRUE.equals(article.getIsPinned()));
        dto.setStatus(article.getStatus() != null ? article.getStatus() : (Boolean.TRUE.equals(article.getIsPublished()) ? "PUBLISHED" : "DRAFT"));
        dto.setSource(article.getSource() != null ? article.getSource() : "local");
        dto.setWordCount(article.getWordCount() != null ? article.getWordCount() : 0);
        dto.setReadingTime(article.getReadingTime() != null ? article.getReadingTime() : 1);
        dto.setPublishedAt(article.getPublishedAt() != null ? article.getPublishedAt() : article.getCreatedAt());
        dto.setCreatedAt(article.getCreatedAt());
        dto.setUpdatedAt(article.getUpdatedAt());
        return dto;
    }
}
