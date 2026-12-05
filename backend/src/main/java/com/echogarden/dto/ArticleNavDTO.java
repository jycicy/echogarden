package com.echogarden.dto;

import com.echogarden.entity.Article;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class ArticleNavDTO {
    private Long id;
    private String title;
    private String slug;
    private OffsetDateTime createdAt;
    private OffsetDateTime publishedAt;

    public static ArticleNavDTO from(Article article) {
        ArticleNavDTO dto = new ArticleNavDTO();
        dto.setId(article.getId());
        dto.setTitle(article.getTitle());
        dto.setSlug(article.getSlug());
        dto.setCreatedAt(article.getCreatedAt());
        dto.setPublishedAt(article.getPublishedAt() != null ? article.getPublishedAt() : article.getCreatedAt());
        return dto;
    }
}
