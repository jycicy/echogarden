package com.echogarden.dto;

import com.echogarden.entity.Article;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 前台公开文章详情 DTO：只暴露阅读页需要的字段，
 * 不带 notionId / source / status / isPublished / notion 同步时间等内部字段。
 * 字段与前端 article/[slug].vue 实际使用保持一致
 * （id、slug、title、content、contentJson、tags、viewCount、readingTime、
 * publishedAt、createdAt），另保留 summary/coverImage/channel/wordCount 等
 * 公开元信息供 SEO 与列表复用。
 */
@Data
public class ArticleDetailDTO {
    private Long id;
    private String title;
    private String slug;
    private String summary;
    private String content;
    private String contentJson;
    private String coverImage;
    private String channel;
    private String[] tags;
    private Integer viewCount;
    private Integer likesCount;
    private Boolean liked;
    private Boolean isPinned;
    private Integer wordCount;
    private Integer readingTime;
    private OffsetDateTime publishedAt;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public static ArticleDetailDTO from(Article article, int viewCount) {
        return from(article, viewCount, article.getLikesCount() != null ? article.getLikesCount() : 0, false);
    }

    public static ArticleDetailDTO from(Article article, int viewCount, int likesCount, boolean liked) {
        ArticleDetailDTO dto = new ArticleDetailDTO();
        dto.setId(article.getId());
        dto.setTitle(article.getTitle());
        dto.setSlug(article.getSlug());
        dto.setSummary(article.getSummary());
        dto.setContent(article.getContentMd());
        dto.setContentJson(article.getContentJson());
        dto.setCoverImage(article.getCoverImage());
        dto.setChannel(article.getChannel() != null ? article.getChannel() : "dev");
        dto.setTags(article.getTags());
        dto.setViewCount(viewCount);
        dto.setLikesCount(likesCount);
        dto.setLiked(liked);
        dto.setIsPinned(Boolean.TRUE.equals(article.getIsPinned()));
        dto.setWordCount(article.getWordCount() != null ? article.getWordCount() : 0);
        dto.setReadingTime(article.getReadingTime() != null ? article.getReadingTime() : 1);
        dto.setPublishedAt(article.getPublishedAt() != null ? article.getPublishedAt() : article.getCreatedAt());
        dto.setCreatedAt(article.getCreatedAt());
        dto.setUpdatedAt(article.getUpdatedAt());
        return dto;
    }
}
