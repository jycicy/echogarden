package com.echogarden.service;

import com.echogarden.entity.Article;
import com.echogarden.mapper.ArticleMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.*;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    private static final int MAX_HISTORY_ROUNDS = 10;
    private static final int MAX_HISTORY_MESSAGES = MAX_HISTORY_ROUNDS * 2;
    private static final int MAX_MESSAGE_CHARS = 4000;
    private static final int MAX_HISTORY_ITEM_CHARS = 2000;
    private static final int MAX_SESSIONS = 2000;

    private final ChatClient chatClient;
    private final ChatClient fallbackChatClient;
    private final ArticleMapper articleMapper;
    private final VectorStore vectorStore;

    // Bounded, expiring session history cache to prevent unbounded heap growth / OOM.
    private final Cache<String, List<Message>> sessionHistory = Caffeine.newBuilder()
            .maximumSize(MAX_SESSIONS)
            .expireAfterAccess(30, TimeUnit.MINUTES)
            .build();

    public ChatService(ChatClient.Builder chatClientBuilder,
                       ArticleMapper articleMapper,
                       VectorStore vectorStore,
                       @Autowired(required = false) @Qualifier("fallbackChatClient") ChatClient fallbackChatClient) {
        this.chatClient = chatClientBuilder.build();
        this.articleMapper = articleMapper;
        this.vectorStore = vectorStore;
        this.fallbackChatClient = fallbackChatClient;
    }

    public String chat(String sessionId, String userMessage) {
        return chat(sessionId, userMessage, null);
    }

    public Flux<String> chatStream(String sessionId, String userMessage) {
        return chatStream(sessionId, userMessage, null);
    }

    public String chatArticle(String sessionId, Long articleId, String userMessage) {
        return chatArticle(sessionId, articleId, userMessage, null);
    }

    public Flux<String> chatArticleStream(String sessionId, Long articleId, String userMessage) {
        return chatArticleStream(sessionId, articleId, userMessage, null);
    }

    private String normalizeSessionId(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return UUID.randomUUID().toString();
        }
        String trimmed = sessionId.trim();
        return trimmed.length() > 128 ? trimmed.substring(0, 128) : trimmed;
    }

    private String validateUserMessage(String userMessage) {
        if (userMessage == null || userMessage.isBlank()) {
            throw new IllegalArgumentException("消息内容不能为空");
        }
        String trimmed = userMessage.trim();
        if (trimmed.length() > MAX_MESSAGE_CHARS) {
            throw new IllegalArgumentException("消息长度不能超过 " + MAX_MESSAGE_CHARS + " 字符");
        }
        return trimmed;
    }

    private List<Message> getOrCreateSession(String sessionId) {
        return sessionHistory.get(sessionId, k -> Collections.synchronizedList(new ArrayList<>()));
    }

    private List<Message> snapshotHistory(List<Message> history) {
        synchronized (history) {
            return new ArrayList<>(history);
        }
    }

    private void appendHistory(List<Message> history, Message message) {
        synchronized (history) {
            history.add(message);
            trimHistory(history);
        }
    }

    private Article requirePublishedArticle(Long articleId) {
        if (articleId == null || articleId <= 0) {
            throw new IllegalArgumentException("文章不存在或未发布");
        }
        Article article = articleMapper.selectById(articleId);
        if (article == null || !Boolean.TRUE.equals(article.getIsPublished())) {
            throw new IllegalArgumentException("文章不存在或未发布");
        }
        return article;
    }

    private String formatReferences(Map<String, String> refsBySlug) {
        if (refsBySlug.isEmpty()) {
            return "";
        }
        StringBuilder refs = new StringBuilder();
        refs.append("\n\n**参考文章：**\n");
        for (Map.Entry<String, String> entry : refsBySlug.entrySet()) {
            refs.append("- [").append(entry.getValue()).append("](/article/").append(entry.getKey()).append(")\n");
        }
        return refs.toString();
    }

    /**
     * Non-streaming chat - returns complete response with RAG references
     */
    public String chat(String sessionId, String userMessage, List<Map<String, String>> historyList) {
        String safeSessionId = normalizeSessionId(sessionId);
        String safeMessage = validateUserMessage(userMessage);
        List<Message> history = historyList != null ? parseHistory(historyList) : getOrCreateSession(safeSessionId);

        // 1. 进行向量检索得到相关上下文段落
        List<Document> similarDocs = new ArrayList<>();
        try {
            similarDocs = vectorStore.similaritySearch(
                    SearchRequest.builder()
                            .query(safeMessage)
                            .topK(4)
                            .build()
            );
        } catch (Exception e) {
            log.error("Failed to perform vector similarity search", e);
        }

        StringBuilder context = new StringBuilder();
        Map<String, String> refsBySlug = new LinkedHashMap<>();

        if (!similarDocs.isEmpty()) {
            context.append("以下是相关的博客文章片段，请你参考这些片段来回答用户问题。如果参考片段中没有包含答案，请根据你掌握的知识进行解答并说明参考资料不足。\n\n");
            for (Document doc : similarDocs) {
                Object titleObj = doc.getMetadata().get("title");
                Object slugObj = doc.getMetadata().get("slug");
                String title = titleObj instanceof String s ? s : null;
                String slug = slugObj instanceof String s ? s : null;
                context.append("--- 片段来自文章【").append(title != null ? title : "未知文章").append("】 ---\n");
                context.append(doc.getText()).append("\n\n");
                if (title != null && !title.isBlank() && slug != null && !slug.isBlank()) {
                    refsBySlug.putIfAbsent(slug, title);
                }
            }
        }

        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(buildSystemPrompt(context.toString())));
        messages.addAll(historyList != null ? history : snapshotHistory(history));
        UserMessage currentUserMsg = new UserMessage(safeMessage);
        messages.add(currentUserMsg);

        if (historyList == null) {
            appendHistory(history, currentUserMsg);
        }

        String response;
        try {
            response = this.chatClient.prompt()
                    .messages(messages)
                    .call()
                    .content();
        } catch (Exception e) {
            if (this.fallbackChatClient != null) {
                log.warn("Primary chat client failed for session {}, attempting fallback...", safeSessionId, e);
                try {
                    response = this.fallbackChatClient.prompt()
                            .messages(messages)
                            .call()
                            .content();
                } catch (Exception fallbackEx) {
                    log.error("Fallback chat client also failed for session {}", safeSessionId, fallbackEx);
                    return "抱歉，AI 服务暂时不可用，请稍后重试。";
                }
            } else {
                log.error("Primary chat client failed and no fallback is configured", e);
                return "抱歉，AI 服务暂时不可用，请稍后重试。";
            }
        }

        if (response == null) {
            response = "抱歉，我无法生成回复。";
        }

        response += formatReferences(refsBySlug);

        if (historyList == null) {
            appendHistory(history, new AssistantMessage(response));
        }
        return response;
    }

    /**
     * SSE streaming chat - emits text chunks as they arrive with RAG references at the end
     */
    public Flux<String> chatStream(String sessionId, String userMessage, List<Map<String, String>> historyList) {
        String safeSessionId = normalizeSessionId(sessionId);
        String safeMessage = validateUserMessage(userMessage);
        List<Message> history = historyList != null ? parseHistory(historyList) : getOrCreateSession(safeSessionId);

        // 1. 进行向量检索得到相关上下文段落
        List<Document> similarDocs = new ArrayList<>();
        try {
            similarDocs = vectorStore.similaritySearch(
                    SearchRequest.builder()
                            .query(safeMessage)
                            .topK(4)
                            .build()
            );
        } catch (Exception e) {
            log.error("Failed to perform vector similarity search in stream", e);
        }

        StringBuilder context = new StringBuilder();
        Map<String, String> refsBySlug = new LinkedHashMap<>();

        if (!similarDocs.isEmpty()) {
            context.append("以下是相关的博客文章片段，请你参考这些片段来回答用户问题。如果参考片段中没有包含答案，请根据你掌握的知识进行解答并说明参考资料不足。\n\n");
            for (Document doc : similarDocs) {
                Object titleObj = doc.getMetadata().get("title");
                Object slugObj = doc.getMetadata().get("slug");
                String title = titleObj instanceof String s ? s : null;
                String slug = slugObj instanceof String s ? s : null;
                context.append("--- 片段来自文章【").append(title != null ? title : "未知文章").append("】 ---\n");
                context.append(doc.getText()).append("\n\n");
                if (title != null && !title.isBlank() && slug != null && !slug.isBlank()) {
                    refsBySlug.putIfAbsent(slug, title);
                }
            }
        }

        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(buildSystemPrompt(context.toString())));
        messages.addAll(historyList != null ? history : snapshotHistory(history));
        UserMessage currentUserMsg = new UserMessage(safeMessage);
        messages.add(currentUserMsg);

        if (historyList == null) {
            appendHistory(history, currentUserMsg);
        }

        // Thread-safe StringBuffer across reactive threads.
        StringBuffer fullResponse = new StringBuffer();

        Flux<String> streamFlux = getStreamFlux(this.chatClient, messages, fullResponse);

        if (this.fallbackChatClient != null) {
            streamFlux = streamFlux.onErrorResume(e -> {
                log.warn("Primary chat stream failed for session {}, attempting fallback...", safeSessionId, e);
                fullResponse.setLength(0);
                return getStreamFlux(this.fallbackChatClient, messages, fullResponse);
            });
        }

        String refsStr = formatReferences(refsBySlug);
        if (!refsStr.isEmpty()) {
            streamFlux = streamFlux.concatWith(Flux.defer(() -> {
                fullResponse.append(refsStr);
                return Flux.just(refsStr);
            }));
        }

        return streamFlux
                .filter(text -> !text.isEmpty())
                .doOnComplete(() -> {
                    String complete = fullResponse.toString();
                    if (!complete.isEmpty() && historyList == null) {
                        appendHistory(history, new AssistantMessage(complete));
                    }
                })
                .doOnError(e -> log.error("Chat stream error for session {}: {}", safeSessionId, e.getMessage()));
    }

    /**
     * Non-streaming chat about a specific published article - loads full text as context
     */
    public String chatArticle(String sessionId, Long articleId, String userMessage, List<Map<String, String>> historyList) {
        String safeSessionId = normalizeSessionId(sessionId);
        String safeMessage = validateUserMessage(userMessage);
        Article article = requirePublishedArticle(articleId);
        List<Message> history = historyList != null ? parseHistory(historyList) : getOrCreateSession(safeSessionId);

        String articleContext = "你正在协助用户阅读文章【" + article.getTitle() + "】。以下是该文章的全文内容：\n\n" +
                "=== 开始 ===\n" +
                (article.getContentMd() != null ? article.getContentMd() : "") + "\n" +
                "=== 结束 ===\n\n" +
                "请结合以上文章的全文内容，回答用户的问题。如果回答中涉及文中的具体段落或代码，请进行引用和解释。\n";

        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(buildSystemPrompt(articleContext)));
        messages.addAll(historyList != null ? history : snapshotHistory(history));
        UserMessage currentUserMsg = new UserMessage(safeMessage);
        messages.add(currentUserMsg);

        if (historyList == null) {
            appendHistory(history, currentUserMsg);
        }

        String response;
        try {
            response = this.chatClient.prompt()
                    .messages(messages)
                    .call()
                    .content();
        } catch (Exception e) {
            if (this.fallbackChatClient != null) {
                log.warn("Primary article chat failed for session {}, attempting fallback...", safeSessionId, e);
                try {
                    response = this.fallbackChatClient.prompt()
                            .messages(messages)
                            .call()
                            .content();
                } catch (Exception fallbackEx) {
                    log.error("Fallback article chat failed for session {}", safeSessionId, fallbackEx);
                    return "抱歉，AI 服务暂时不可用，请稍后重试。";
                }
            } else {
                log.error("Primary article chat failed and no fallback is configured", e);
                return "抱歉，AI 服务暂时不可用，请稍后重试。";
            }
        }

        if (response != null && !response.isEmpty() && historyList == null) {
            appendHistory(history, new AssistantMessage(response));
        }
        return response != null ? response : "抱歉，我无法针对此文章生成回复。";
    }

    /**
     * SSE streaming chat about a specific published article - loads full text as context
     */
    public Flux<String> chatArticleStream(String sessionId, Long articleId, String userMessage, List<Map<String, String>> historyList) {
        String safeSessionId = normalizeSessionId(sessionId);
        String safeMessage = validateUserMessage(userMessage);
        Article article = requirePublishedArticle(articleId);
        List<Message> history = historyList != null ? parseHistory(historyList) : getOrCreateSession(safeSessionId);

        String articleContext = "你正在协助用户阅读文章【" + article.getTitle() + "】。以下是该文章的全文内容：\n\n" +
                "=== 开始 ===\n" +
                (article.getContentMd() != null ? article.getContentMd() : "") + "\n" +
                "=== 结束 ===\n\n" +
                "请结合以上文章的全文内容，回答用户的问题。如果回答中涉及文中的具体段落或代码，请进行引用和解释。\n";

        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(buildSystemPrompt(articleContext)));
        messages.addAll(historyList != null ? history : snapshotHistory(history));
        UserMessage currentUserMsg = new UserMessage(safeMessage);
        messages.add(currentUserMsg);

        if (historyList == null) {
            appendHistory(history, currentUserMsg);
        }

        StringBuffer fullResponse = new StringBuffer();

        Flux<String> streamFlux = getStreamFlux(this.chatClient, messages, fullResponse);

        if (this.fallbackChatClient != null) {
            streamFlux = streamFlux.onErrorResume(e -> {
                log.warn("Primary article chat stream failed for session {}, attempting fallback...", safeSessionId, e);
                fullResponse.setLength(0);
                return getStreamFlux(this.fallbackChatClient, messages, fullResponse);
            });
        }

        return streamFlux
                .filter(text -> !text.isEmpty())
                .doOnComplete(() -> {
                    String complete = fullResponse.toString();
                    if (!complete.isEmpty() && historyList == null) {
                        appendHistory(history, new AssistantMessage(complete));
                    }
                })
                .doOnError(e -> log.error("Article chat stream error for session {}: {}", safeSessionId, e.getMessage()));
    }

    /**
     * Parse untrusted frontend history payload safely:
     * - rejects client-supplied "system" role (prevents system prompt injection)
     * - caps rounds and per-message length to prevent token/cost exhaustion
     */
    private List<Message> parseHistory(List<Map<String, String>> historyList) {
        List<Message> messages = new ArrayList<>();
        if (historyList == null || historyList.isEmpty()) {
            return messages;
        }
        int start = Math.max(0, historyList.size() - MAX_HISTORY_MESSAGES);
        for (int i = start; i < historyList.size(); i++) {
            Map<String, String> msgMap = historyList.get(i);
            if (msgMap == null) continue;
            Object roleObj = msgMap.get("role");
            Object contentObj = msgMap.containsKey("content") ? msgMap.get("content") : msgMap.get("text");
            if (!(roleObj instanceof String role) || !(contentObj instanceof String rawContent)) {
                continue;
            }
            String content = rawContent.trim();
            if (content.isEmpty()) continue;
            if (content.length() > MAX_HISTORY_ITEM_CHARS) {
                content = content.substring(0, MAX_HISTORY_ITEM_CHARS);
            }
            if ("user".equals(role)) {
                messages.add(new UserMessage(content));
            } else if ("assistant".equals(role)) {
                messages.add(new AssistantMessage(content));
            }
            // Explicitly ignore "system" role from untrusted clients.
        }
        return messages;
    }

    private Flux<String> getStreamFlux(ChatClient client, List<Message> messages, StringBuffer fullResponse) {
        return client.prompt()
                .messages(messages)
                .stream()
                .content()
                .map(token -> {
                    if (token != null) {
                        fullResponse.append(token);
                    }
                    return token != null ? token : "";
                });
    }

    public void clearSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) return;
        sessionHistory.invalidate(sessionId.trim());
    }

    public int getSessionHistorySize(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) return 0;
        List<Message> history = sessionHistory.getIfPresent(sessionId.trim());
        if (history == null) return 0;
        synchronized (history) {
            return history.size();
        }
    }

    private String buildSystemPrompt(String context) {
        StringBuilder sb = new StringBuilder();
        sb.append("你是 EchoGarden 博客的 AI 助手。你可以回答关于博客文章内容、技术问题等。\n");
        sb.append("回答要简洁、友好、有帮助。如果不确定，诚实地说不知道。\n\n");
        if (context != null && !context.isEmpty()) {
            sb.append(context);
        }
        return sb.toString();
    }

    /** Caller must hold monitor on history. */
    private void trimHistory(List<Message> history) {
        while (history.size() > MAX_HISTORY_MESSAGES) {
            history.remove(0);
        }
    }
}
