package com.echogarden.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.echogarden.handler.StringArrayTypeHandler;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName(value = "article", autoResultMap = true)
public class Article {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String notionId;

    private String title;

    private String slug;

    private String summary;

    @JsonProperty("content")
    private String contentMd;

    @TableField("content_json")
    private String contentJson;

    @TableField("cover_image")
    private String coverImage;

    private String channel;

    @TableField(typeHandler = StringArrayTypeHandler.class)
    private String[] tags;

    @TableField("view_count")
    private Integer viewCount;

    @TableField("likes_count")
    private Integer likesCount;

    @TableField("is_published")
    private Boolean isPublished;

    @TableField("is_pinned")
    private Boolean isPinned;

    private String status;

    private String source;

    @TableField("word_count")
    private Integer wordCount;

    @TableField("reading_time")
    private Integer readingTime;

    @TableField("published_at")
    private OffsetDateTime publishedAt;

    @TableField("notion_created")
    private OffsetDateTime notionCreated;

    @TableField("notion_updated")
    private OffsetDateTime notionUpdated;

    @TableField(fill = FieldFill.INSERT)
    private OffsetDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private OffsetDateTime updatedAt;
}
