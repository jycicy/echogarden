package com.echogarden.security;

import com.echogarden.config.RateLimitConfig;
import com.echogarden.entity.Article;
import com.echogarden.entity.AuthCaptchaChallenge;
import com.echogarden.entity.GuestbookMessage;
import com.echogarden.mapper.ArticleMapper;
import com.echogarden.mapper.AuthCaptchaChallengeMapper;
import com.echogarden.service.CaptchaService;
import com.echogarden.service.ChatService;
import com.echogarden.service.MediaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.VectorStore;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class SecurityAndPerfTest {

    @Test
    void rateLimitNormalizesMatrixParamsAndSlashes() {
        assertEquals("/api/auth/login", RateLimitConfig.normalizePath("/api/auth/login;jsessionid=1"));
        assertEquals("/api/admin/login", RateLimitConfig.normalizePath("/api//admin/login;v=1/"));
        assertEquals("/", RateLimitConfig.normalizePath("///"));
        assertEquals("/", RateLimitConfig.normalizePath(""));
        assertEquals("/api/chat", RateLimitConfig.normalizePath("/api/chat;foo=bar/"));
    }

    @Test
    void guestbookMessageOmitsAuthorEmailInJson() throws Exception {
        GuestbookMessage msg = new GuestbookMessage();
        msg.setId(1L);
        msg.setAuthorName("Alice");
        msg.setAuthorEmail("alice@secret.example");
        msg.setContent("Hello world");

        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(msg);

        assertFalse(json.contains("authorEmail"), "authorEmail must never leak in API JSON");
        assertFalse(json.contains("alice@secret.example"), "email value must never leak in API JSON");
        assertTrue(json.contains("Alice"));
    }

    @Test
    void mediaServiceValidatesRasterMagicBytesAndBlocksSvgHtml() {
        byte[] png = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13};
        byte[] jpg = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 16, 'J', 'F', 'I', 'F', 0, 1};
        byte[] gif = "GIF89a\u0001\u0000\u0001\u0000\u0000\u0000".getBytes(StandardCharsets.ISO_8859_1);
        byte[] webp = "RIFF\u0020\u0000\u0000\u0000WEBP".getBytes(StandardCharsets.ISO_8859_1);
        byte[] svg = "<svg xmlns='http://www.w3.org/2000/svg'><script>alert(1)</script></svg>".getBytes(StandardCharsets.UTF_8);
        byte[] html = "<!DOCTYPE html><html><body>xss</body></html>".getBytes(StandardCharsets.UTF_8);

        assertEquals("png", MediaService.detectRasterImage(png).ext());
        assertEquals("jpg", MediaService.detectRasterImage(jpg).ext());
        assertEquals("gif", MediaService.detectRasterImage(gif).ext());
        assertEquals("webp", MediaService.detectRasterImage(webp).ext());
        assertNull(MediaService.detectRasterImage(svg));
        assertNull(MediaService.detectRasterImage(html));
        assertNull(MediaService.detectRasterImage(new byte[]{1, 2, 3}));
    }

    @Test
    void captchaHmacCreateAndVerifyIsFastAndRejectsWrongOrReplayed() {
        AuthCaptchaChallengeMapper mapper = mock(AuthCaptchaChallengeMapper.class);
        CaptchaService service = new CaptchaService(mapper, "test-jwt-secret-key-at-least-16");

        // Warm up JCE HmacSHA256 provider once before timing steady-state latency
        service.create(CaptchaService.PURPOSE_REGISTER, "127.0.0.1");
        clearInvocations(mapper);

        long startNs = System.nanoTime();
        Map<String, Object> created = service.create(CaptchaService.PURPOSE_REGISTER, "127.0.0.1");
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
        assertTrue(elapsedMs < 20, "HMAC captcha creation should take <20ms, got " + elapsedMs + "ms");

        ArgumentCaptor<AuthCaptchaChallenge> captor = ArgumentCaptor.forClass(AuthCaptchaChallenge.class);
        verify(mapper).insert(captor.capture());
        AuthCaptchaChallenge stored = captor.getValue();
        assertTrue(stored.getAnswerHash().startsWith("hmac1:"), "Expected HMAC hash prefix");

        String question = (String) created.get("question");
        String answer = String.valueOf(evalQuestion(question));

        when(mapper.selectById(stored.getId())).thenReturn(stored);
        when(mapper.consume(eq(stored.getId()), eq(CaptchaService.PURPOSE_REGISTER), any(OffsetDateTime.class)))
                .thenReturn(1)
                .thenReturn(0);

        // Correct answer succeeds once
        assertDoesNotThrow(() -> service.verifyAndConsume(CaptchaService.PURPOSE_REGISTER, stored.getId(), answer));

        // Replay rejected
        assertThrows(IllegalArgumentException.class,
                () -> service.verifyAndConsume(CaptchaService.PURPOSE_REGISTER, stored.getId(), answer));

        // Wrong answer rejected
        when(mapper.consume(eq(stored.getId()), eq(CaptchaService.PURPOSE_REGISTER), any(OffsetDateTime.class)))
                .thenReturn(1);
        assertThrows(IllegalArgumentException.class,
                () -> service.verifyAndConsume(CaptchaService.PURPOSE_REGISTER, stored.getId(), "9999"));
    }

    @Test
    void chatServiceRejectsUnpublishedDraftArticle() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        ChatClient client = mock(ChatClient.class);
        when(builder.build()).thenReturn(client);
        ArticleMapper articleMapper = mock(ArticleMapper.class);
        VectorStore vectorStore = mock(VectorStore.class);

        Article draft = new Article();
        draft.setId(42L);
        draft.setTitle("Secret Draft");
        draft.setContentMd("Private content");
        draft.setIsPublished(false);
        when(articleMapper.selectById(42L)).thenReturn(draft);

        ChatService chatService = new ChatService(builder, articleMapper, vectorStore, null);

        assertThrows(IllegalArgumentException.class,
                () -> chatService.chatArticle("s1", 42L, "Summarize this draft"));
    }

    private static int evalQuestion(String q) {
        String[] parts = q.replace(" = ?", "").trim().split("\\s+");
        int a = Integer.parseInt(parts[0]);
        String op = parts[1];
        int b = Integer.parseInt(parts[2]);
        return switch (op) {
            case "+" -> a + b;
            case "-" -> a - b;
            case "×" -> a * b;
            case "÷" -> a / b;
            default -> throw new IllegalArgumentException("Unexpected operator: " + op);
        };
    }
}
