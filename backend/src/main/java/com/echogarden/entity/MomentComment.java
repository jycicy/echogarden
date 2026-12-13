package com.echogarden.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName("moment_comment")
public class MomentComment {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("moment_id")
    private Long momentId;

    @TableField("user_id")
    private Long userId;

    @TableField("author_name")
    private String authorName;

    @TableField("author_avatar")
    private String authorAvatar;

    @TableField("is_admin")
    private Boolean isAdmin;

    private String content;

    @TableField("likes_count")
    private Integer likesCount;

    @TableField(fill = FieldFill.INSERT)
    private OffsetDateTime createdAt;
}
