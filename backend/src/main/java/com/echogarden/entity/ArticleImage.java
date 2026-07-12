package com.echogarden.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 文章图片映射
 */
@Data
@TableName("article_images")
public class ArticleImage {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long articleId;

    private String remoteUrl;

    private String localName;

    @TableField(fill = FieldFill.INSERT)
    private OffsetDateTime createdAt;
}
