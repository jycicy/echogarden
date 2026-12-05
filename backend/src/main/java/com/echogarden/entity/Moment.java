package com.echogarden.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.echogarden.handler.StringArrayTypeHandler;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName(value = "moment", autoResultMap = true)
public class Moment {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("author_name")
    private String authorName;

    @TableField("author_avatar")
    private String authorAvatar;

    private String content;

    @TableField(typeHandler = StringArrayTypeHandler.class)
    private String[] images;

    private String mood;

    private String location;

    @TableField("likes_count")
    private Integer likesCount;

    @TableField("is_pinned")
    private Boolean isPinned;

    @TableField(fill = FieldFill.INSERT)
    private OffsetDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private OffsetDateTime updatedAt;
}
