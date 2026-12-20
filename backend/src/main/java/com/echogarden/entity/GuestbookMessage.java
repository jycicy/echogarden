package com.echogarden.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName("guestbook_message")
public class GuestbookMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("parent_id")
    private Long parentId;

    @TableField("user_id")
    private Long userId;

    @TableField("author_name")
    private String authorName;

    @JsonIgnore
    @TableField("author_email")
    private String authorEmail;

    @TableField("author_avatar")
    private String authorAvatar;

    @TableField("is_admin")
    private Boolean isAdmin;

    private String content;

    private String mood;

    @TableField("is_pinned")
    private Boolean isPinned;

    @TableField("likes_count")
    private Integer likesCount;

    @TableField(fill = FieldFill.INSERT)
    private OffsetDateTime createdAt;
}
