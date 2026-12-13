package com.echogarden.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.echogarden.entity.AuthCaptchaChallenge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.OffsetDateTime;

@Mapper
public interface AuthCaptchaChallengeMapper extends BaseMapper<AuthCaptchaChallenge> {

    /**
     * Atomically consume a still-valid challenge. Returns 1 when this call is the
     * one that consumed it, 0 when it was already used or has expired.
     */
    @Update("UPDATE auth_captcha_challenge SET consumed_at = #{now} " +
            "WHERE id = #{id} AND purpose = #{purpose} " +
            "AND consumed_at IS NULL AND expires_at > #{now}")
    int consume(@Param("id") String id,
                @Param("purpose") String purpose,
                @Param("now") OffsetDateTime now);
}
