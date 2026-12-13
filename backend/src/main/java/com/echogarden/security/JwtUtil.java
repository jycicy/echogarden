package com.echogarden.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

@Component
public class JwtUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Base64.Encoder B64_ENC = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder B64_DEC = Base64.getUrlDecoder();

    private final byte[] secretBytes;
    private final long ttlSeconds;

    public JwtUtil(
            @Value("${blog.admin.jwt-secret:}") String secret,
            @Value("${blog.admin.token-ttl-hours:168}") long ttlHours
    ) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("JWT_SECRET must be set to at least 32 characters");
        }
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.ttlSeconds = ttlHours * 3600L;
    }

    public String generateToken(Long userId, String username, String role) {
        try {
            long now = Instant.now().getEpochSecond();
            long exp = now + ttlSeconds;

            String headerJson = MAPPER.writeValueAsString(Map.of("alg", "HS256", "typ", "JWT"));
            String payloadJson = MAPPER.writeValueAsString(Map.of(
                    "sub", String.valueOf(userId),
                    "username", username,
                    "role", role != null ? role : "USER",
                    "iat", now,
                    "exp", exp
            ));

            String headerB64 = B64_ENC.encodeToString(headerJson.getBytes(StandardCharsets.UTF_8));
            String payloadB64 = B64_ENC.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
            String signingInput = headerB64 + "." + payloadB64;
            String signature = sign(signingInput);
            return signingInput + "." + signature;
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate JWT token", e);
        }
    }

    public Claims verifyToken(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return null;
        }
        try {
            String signingInput = parts[0] + "." + parts[1];
            String expectedSig = sign(signingInput);
            if (!MessageDigest.isEqual(
                    expectedSig.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                return null;
            }

            byte[] payloadBytes = B64_DEC.decode(parts[1]);
            Map<String, Object> payload = MAPPER.readValue(payloadBytes, new TypeReference<>() {});
            long exp = ((Number) payload.get("exp")).longValue();
            if (Instant.now().getEpochSecond() > exp) {
                return null;
            }

            Long userId = Long.parseLong(String.valueOf(payload.get("sub")));
            String username = String.valueOf(payload.get("username"));
            String role = payload.get("role") != null ? String.valueOf(payload.get("role")) : "USER";
            return new Claims(userId, username, role);
        } catch (Exception e) {
            return null;
        }
    }

    public Claims extractFromAuthorizationHeader(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        return verifyToken(authHeader.substring(7).trim());
    }

    private String sign(String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secretBytes, "HmacSHA256"));
        byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return B64_ENC.encodeToString(raw);
    }

    public record Claims(Long userId, String username, String role) {
    }
}
