package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.echogarden.entity.AuthCaptchaChallenge;
import com.echogarden.mapper.AuthCaptchaChallengeMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 注册用数学验证码：后端生成题目并只保存答案哈希，一次作答即失效。
 */
@Service
public class CaptchaService {

    private static final Logger log = LoggerFactory.getLogger(CaptchaService.class);

    public static final String PURPOSE_REGISTER = "REGISTER";
    public static final int VALID_SECONDS = 300;

    private final AuthCaptchaChallengeMapper challengeMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();

    public CaptchaService(AuthCaptchaChallengeMapper challengeMapper) {
        this.challengeMapper = challengeMapper;
    }

    public Map<String, Object> create(String purpose, String requestIp) {
        int a;
        int b;
        int answer;
        String symbol;

        switch (random.nextInt(4)) {
            case 0 -> {
                // 加法：结果不超过 100
                a = 10 + random.nextInt(51);          // 10 - 60
                b = 2 + random.nextInt(100 - a - 1);   // 保证 a + b <= 100
                answer = a + b;
                symbol = "+";
            }
            case 1 -> {
                // 减法：结果不为负
                a = 20 + random.nextInt(80);           // 20 - 99
                b = 2 + random.nextInt(a - 1);         // 2 - a-1
                answer = a - b;
                symbol = "-";
            }
            case 2 -> {
                // 乘法：一位数乘一位数
                a = 2 + random.nextInt(8);
                b = 2 + random.nextInt(8);
                answer = a * b;
                symbol = "×";
            }
            default -> {
                // 除法：必须整除
                b = 2 + random.nextInt(8);
                answer = 2 + random.nextInt(8);
                a = b * answer;
                symbol = "÷";
            }
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        AuthCaptchaChallenge challenge = new AuthCaptchaChallenge();
        challenge.setId(UUID.randomUUID().toString().replace("-", ""));
        challenge.setPurpose(purpose);
        challenge.setAnswerHash(encoder.encode(String.valueOf(answer)));
        challenge.setExpiresAt(now.plusSeconds(VALID_SECONDS));
        challenge.setRequestIp(requestIp);
        challenge.setCreatedAt(now);
        challengeMapper.insert(challenge);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("challengeId", challenge.getId());
        res.put("question", a + " " + symbol + " " + b + " = ?");
        res.put("expiresInSeconds", VALID_SECONDS);
        return res;
    }

    /**
     * 校验并消费验证码。无论答对答错，这道题都会立即失效。
     */
    public void verifyAndConsume(String purpose, String challengeId, String answer) {
        if (challengeId == null || challengeId.isBlank()) {
            throw new IllegalArgumentException("验证码已失效，请刷新后重试");
        }
        if (answer == null || answer.isBlank()) {
            throw new IllegalArgumentException("请填写验证码答案");
        }

        AuthCaptchaChallenge challenge = challengeMapper.selectById(challengeId.trim());
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        if (challenge == null
                || !purpose.equals(challenge.getPurpose())
                || challenge.getConsumedAt() != null
                || challenge.getExpiresAt() == null
                || challenge.getExpiresAt().isBefore(now)) {
            throw new IllegalArgumentException("验证码已过期或已使用，请刷新后重试");
        }

        int consumed = challengeMapper.consume(challengeId.trim(), purpose, now);
        if (consumed == 0) {
            throw new IllegalArgumentException("验证码已过期或已使用，请刷新后重试");
        }

        if (!encoder.matches(answer.trim(), challenge.getAnswerHash())) {
            throw new IllegalArgumentException("验证码答案错误，请重新计算");
        }
    }

    /** 定期清理两小时前过期的题目，避免表无限增长。 */
    @Scheduled(fixedDelay = 3600_000L)
    public void cleanupExpired() {
        try {
            OffsetDateTime cutoff = OffsetDateTime.now(ZoneOffset.UTC).minusHours(2);
            int removed = challengeMapper.delete(new LambdaQueryWrapper<AuthCaptchaChallenge>()
                    .lt(AuthCaptchaChallenge::getExpiresAt, cutoff));
            if (removed > 0) {
                log.info("Cleaned up {} expired captcha challenges", removed);
            }
        } catch (Exception e) {
            log.debug("Captcha cleanup skipped: {}", e.getMessage());
        }
    }
}
