package com.echogarden.controller;

import com.echogarden.service.ChatService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * SSE streaming chat endpoint
     * POST /api/chat/stream
     * Returns text/event-stream of text chunks
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestBody Map<String, Object> body) {
        String sessionId = (String) body.getOrDefault("sessionId", UUID.randomUUID().toString());
        String message = (String) body.get("message");
        List<Map<String, String>> history = (List<Map<String, String>>) body.get("history");

        if (message == null || message.trim().isEmpty()) {
            return Flux.error(new IllegalArgumentException("message is required"));
        }

        return chatService.chatStream(sessionId, message, history);
    }

    /**
     * Non-streaming chat endpoint
     * POST /api/chat
     * Returns complete response as JSON
     */
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> chat(@RequestBody Map<String, Object> body) {
        String sessionId = (String) body.getOrDefault("sessionId", UUID.randomUUID().toString());
        String message = (String) body.get("message");
        List<Map<String, String>> history = (List<Map<String, String>>) body.get("history");

        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "message is required"
            ));
        }

        String response = chatService.chat(sessionId, message, history);
        return ResponseEntity.ok(Map.of(
                "sessionId", sessionId,
                "message", response,
                "historySize", history != null ? history.size() : chatService.getSessionHistorySize(sessionId)
        ));
    }

    /**
     * Non-streaming article chat endpoint
     * POST /api/chat/article
     */
    @PostMapping(value = "/article", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> chatArticle(@RequestBody Map<String, Object> body) {
        String sessionId = (String) body.getOrDefault("sessionId", UUID.randomUUID().toString());
        String message = (String) body.get("message");
        Number articleIdNum = (Number) body.get("articleId");
        List<Map<String, String>> history = (List<Map<String, String>>) body.get("history");

        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "message is required"));
        }
        if (articleIdNum == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "articleId is required"));
        }

        String response = chatService.chatArticle(sessionId, articleIdNum.longValue(), message, history);
        return ResponseEntity.ok(Map.of(
                "sessionId", sessionId,
                "message", response,
                "historySize", history != null ? history.size() : chatService.getSessionHistorySize(sessionId)
        ));
    }

    /**
     * SSE streaming article chat endpoint
     * POST /api/chat/article/stream
     */
    @PostMapping(value = "/article/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatArticleStream(@RequestBody Map<String, Object> body) {
        String sessionId = (String) body.getOrDefault("sessionId", UUID.randomUUID().toString());
        String message = (String) body.get("message");
        Number articleIdNum = (Number) body.get("articleId");
        List<Map<String, String>> history = (List<Map<String, String>>) body.get("history");

        if (message == null || message.trim().isEmpty()) {
            return Flux.error(new IllegalArgumentException("message is required"));
        }
        if (articleIdNum == null) {
            return Flux.error(new IllegalArgumentException("articleId is required"));
        }

        return chatService.chatArticleStream(sessionId, articleIdNum.longValue(), message, history);
    }

    /**
     * Clear session history
     * DELETE /api/chat/session/{sessionId}
     */
    @DeleteMapping("/session/{sessionId}")
    public ResponseEntity<Map<String, Object>> clearSession(@PathVariable String sessionId) {
        chatService.clearSession(sessionId);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "sessionId", sessionId,
                "message", "Session cleared"
        ));
    }

    /**
     * Get session info
     * GET /api/chat/session/{sessionId}
     */
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<Map<String, Object>> getSession(@PathVariable String sessionId) {
        int historySize = chatService.getSessionHistorySize(sessionId);
        return ResponseEntity.ok(Map.of(
                "sessionId", sessionId,
                "historySize", historySize
        ));
    }
}
