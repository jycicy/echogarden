package com.echogarden.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName("auth_captcha_challenge")
public class AuthCaptchaChallenge {

    @TableId(type = IdType.INPUT)
    private String id;

    private String purpose;

    @TableField("answer_hash")
    private String answerHash;

    @TableField("expires_at")
    private OffsetDateTime expiresAt;

    @TableField("consumed_at")
    private OffsetDateTime consumedAt;

    @TableField("request_ip")
    private String requestIp;

    @TableField("created_at")
    private OffsetDateTime createdAt;
}
