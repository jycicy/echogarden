package com.echogarden.controller;

import com.echogarden.service.ChatService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestBody Map<String, Object> body) {
        String sessionId = extractSessionId(body);
        String message = extractString(body, "message");
        List<Map<String, String>> history = extractHistory(body);

        if (message == null || message.trim().isEmpty()) {
            return Flux.error(new IllegalArgumentException("message is required"));
        }
        return chatService.chatStream(sessionId, message, history);
    }

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> chat(@RequestBody Map<String, Object> body) {
        String sessionId = extractSessionId(body);
        String message = extractString(body, "message");
        List<Map<String, String>> history = extractHistory(body);

        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "message is required"));
        }

        String response = chatService.chat(sessionId, message, history);
        return ResponseEntity.ok(Map.of(
                "sessionId", sessionId,
                "message", response,
                "historySize", history != null ? history.size() : chatService.getSessionHistorySize(sessionId)
        ));
    }

    @PostMapping(value = "/article", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> chatArticle(@RequestBody Map<String, Object> body) {
        String sessionId = extractSessionId(body);
        String message = extractString(body, "message");
        Long articleId = extractLong(body, "articleId");
        List<Map<String, String>> history = extractHistory(body);

        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "message is required"));
        }
        if (articleId == null || articleId <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "articleId is required"));
        }

        String response = chatService.chatArticle(sessionId, articleId, message, history);
        return ResponseEntity.ok(Map.of(
                "sessionId", sessionId,
                "message", response,
                "historySize", history != null ? history.size() : chatService.getSessionHistorySize(sessionId)
        ));
    }

    @PostMapping(value = "/article/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatArticleStream(@RequestBody Map<String, Object> body) {
        String sessionId = extractSessionId(body);
        String message = extractString(body, "message");
        Long articleId = extractLong(body, "articleId");
        List<Map<String, String>> history = extractHistory(body);

        if (message == null || message.trim().isEmpty()) {
            return Flux.error(new IllegalArgumentException("message is required"));
        }
        if (articleId == null || articleId <= 0) {
            return Flux.error(new IllegalArgumentException("articleId is required"));
        }

        return chatService.chatArticleStream(sessionId, articleId, message, history);
    }

    @DeleteMapping("/session/{sessionId}")
    public ResponseEntity<Map<String, Object>> clearSession(@PathVariable String sessionId) {
        chatService.clearSession(sessionId);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "sessionId", sessionId,
                "message", "Session cleared"
        ));
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<Map<String, Object>> getSession(@PathVariable String sessionId) {
        int historySize = chatService.getSessionHistorySize(sessionId);
        return ResponseEntity.ok(Map.of(
                "sessionId", sessionId,
                "historySize", historySize
        ));
    }

    private String extractSessionId(Map<String, Object> body) {
        Object val = body != null ? body.get("sessionId") : null;
        if (val instanceof String s && !s.isBlank()) {
            String trimmed = s.trim();
            return trimmed.length() > 128 ? trimmed.substring(0, 128) : trimmed;
        }
        return UUID.randomUUID().toString();
    }

    private String extractString(Map<String, Object> body, String key) {
        Object val = body != null ? body.get(key) : null;
        return val instanceof String s ? s : null;
    }

    private Long extractLong(Map<String, Object> body, String key) {
        Object val = body != null ? body.get(key) : null;
        if (val instanceof Number n) {
            return n.longValue();
        }
        if (val instanceof String s && !s.isBlank()) {
            try {
                return Long.parseLong(s.trim());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, String>> extractHistory(Map<String, Object> body) {
        Object val = body != null ? body.get("history") : null;
        if (!(val instanceof List<?> rawList)) {
            return null;
        }
        List<Map<String, String>> result = new ArrayList<>();
        for (Object item : rawList) {
            if (item instanceof Map<?, ?> rawMap) {
                Map<String, String> entry = new HashMap<>();
                for (Map.Entry<?, ?> e : rawMap.entrySet()) {
                    if (e.getKey() instanceof String k && e.getValue() instanceof String v) {
                        entry.put(k, v);
                    }
                }
                result.add(entry);
            }
        }
        return result;
    }
}
