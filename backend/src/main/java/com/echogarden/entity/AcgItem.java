package com.echogarden.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.echogarden.handler.StringArrayTypeHandler;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName(value = "acg_item", autoResultMap = true)
public class AcgItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String category;

    @TableField("cover_url")
    private String coverUrl;

    @TableField(value = "gallery", typeHandler = StringArrayTypeHandler.class)
    private String[] gallery;

    private String status;

    private Integer rating;

    @TableField("likes_count")
    private Integer likesCount;

    private String comment;

    @TableField(typeHandler = StringArrayTypeHandler.class)
    private String[] tags;

    @TableField("link_url")
    private String linkUrl;

    @TableField("article_slug")
    private String articleSlug;

    @TableField("is_featured")
    private Boolean isFeatured;

    @TableField(fill = FieldFill.INSERT)
    private OffsetDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private OffsetDateTime updatedAt;
}
