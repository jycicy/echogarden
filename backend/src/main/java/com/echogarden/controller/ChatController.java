package com.echogarden.controller;

import com.echogarden.service.ChatService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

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
    public Flux<String> chatStream(@RequestBody Map<String, String> body) {
        String sessionId = body.getOrDefault("sessionId", UUID.randomUUID().toString());
        String message = body.get("message");

        if (message == null || message.trim().isEmpty()) {
            return Flux.error(new IllegalArgumentException("message is required"));
        }

        return chatService.chatStream(sessionId, message);
    }

    /**
     * Non-streaming chat endpoint
     * POST /api/chat
     * Returns complete response as JSON
     */
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> chat(@RequestBody Map<String, String> body) {
        String sessionId = body.getOrDefault("sessionId", UUID.randomUUID().toString());
        String message = body.get("message");

        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "message is required"
            ));
        }

        String response = chatService.chat(sessionId, message);
        return ResponseEntity.ok(Map.of(
                "sessionId", sessionId,
                "message", response,
                "historySize", chatService.getSessionHistorySize(sessionId)
        ));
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
