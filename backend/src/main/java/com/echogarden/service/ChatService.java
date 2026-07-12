package com.echogarden.service;

import com.echogarden.entity.Article;
import com.echogarden.mapper.ArticleMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.*;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    private static final int MAX_HISTORY_ROUNDS = 10;

    private final ChatClient chatClient;
    private final ArticleMapper articleMapper;

    // sessionId -> message history
    private final ConcurrentHashMap<String, List<Message>> sessionHistory = new ConcurrentHashMap<>();

    public ChatService(ChatClient.Builder chatClientBuilder, ArticleMapper articleMapper) {
        this.chatClient = chatClientBuilder.build();
        this.articleMapper = articleMapper;
    }

    /**
     * Non-streaming chat - returns complete response
     */
    public String chat(String sessionId, String userMessage) {
        List<Message> history = sessionHistory.computeIfAbsent(sessionId, k -> new ArrayList<>());

        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(buildSystemPrompt()));
        messages.addAll(history);
        UserMessage currentUserMsg = new UserMessage(userMessage);
        messages.add(currentUserMsg);
        history.add(currentUserMsg);
        trimHistory(history);

        log.debug("Chat request - session: {}, history size: {}, message: {}",
                sessionId, history.size(), userMessage);

        try {
            String response = this.chatClient.prompt()
                    .messages(messages)
                    .call()
                    .content();

            if (response != null && !response.isEmpty()) {
                history.add(new AssistantMessage(response));
                trimHistory(history);
            }
            return response != null ? response : "抱歉，我无法生成回复。";
        } catch (Exception e) {
            log.error("Chat error for session {}: {}", sessionId, e.getMessage());
            return "抱歉，服务出现错误：" + e.getMessage();
        }
    }

    /**
     * SSE streaming chat - emits text chunks as they arrive
     * Returns Flux<String> of text content only
     */
    public Flux<String> chatStream(String sessionId, String userMessage) {
        List<Message> history = sessionHistory.computeIfAbsent(sessionId, k -> new ArrayList<>());

        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(buildSystemPrompt()));
        messages.addAll(history);
        UserMessage currentUserMsg = new UserMessage(userMessage);
        messages.add(currentUserMsg);
        history.add(currentUserMsg);
        trimHistory(history);

        StringBuilder fullResponse = new StringBuilder();

        return this.chatClient.prompt()
                .messages(messages)
                .stream()
                .chatResponse()
                .map(response -> {
                    String text = response.getResult().getOutput().getText();
                    if (text != null) {
                        fullResponse.append(text);
                    }
                    return text != null ? text : "";
                })
                .filter(text -> !text.isEmpty())
                .doOnComplete(() -> {
                    String complete = fullResponse.toString();
                    if (!complete.isEmpty()) {
                        history.add(new AssistantMessage(complete));
                        trimHistory(history);
                    }
                })
                .doOnError(e -> log.error("Chat stream error for session {}: {}", sessionId, e.getMessage()));
    }

    /**
     * Clear session history
     */
    public void clearSession(String sessionId) {
        sessionHistory.remove(sessionId);
        log.debug("Cleared session: {}", sessionId);
    }

    /**
     * Get session history size
     */
    public int getSessionHistorySize(String sessionId) {
        List<Message> history = sessionHistory.get(sessionId);
        return history != null ? history.size() : 0;
    }

    /**
     * Build system prompt with RAG context from published articles
     */
    private String buildSystemPrompt() {
        StringBuilder sb = new StringBuilder();
        sb.append("你是 EchoGarden 博客的 AI 助手。你可以回答关于博客文章内容、技术问题等。\n");
        sb.append("回答要简洁、友好、有帮助。如果不确定，诚实地说不知道。\n\n");

        List<Article> articles = articleMapper.selectList(
                new QueryWrapper<Article>()
                        .eq("is_published", true)
                        .orderByDesc("notion_updated")
                        .last("LIMIT 20")
        );

        if (!articles.isEmpty()) {
            sb.append("以下是博客中的文章，你可以基于这些内容回答问题：\n\n");
            for (Article article : articles) {
                sb.append("【").append(article.getTitle()).append("】");
                if (article.getTags() != null && article.getTags().length > 0) {
                    sb.append(" 标签: ").append(String.join(", ", article.getTags()));
                }
                sb.append("\n");
                if (article.getSummary() != null && !article.getSummary().isEmpty()) {
                    sb.append("摘要: ").append(article.getSummary()).append("\n");
                }
                sb.append("\n");
            }
        }

        return sb.toString();
    }

    /**
     * Trim history to keep only MAX_HISTORY_ROUNDS rounds
     */
    private void trimHistory(List<Message> history) {
        int maxMessages = MAX_HISTORY_ROUNDS * 2;
        while (history.size() > maxMessages) {
            history.remove(0);
            if (!history.isEmpty()) {
                history.remove(0);
            }
        }
    }
}
