package com.echogarden.service;

import com.echogarden.entity.Article;
import com.echogarden.mapper.ArticleMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.*;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    private static final int MAX_HISTORY_ROUNDS = 10;

    private final ChatClient chatClient;
    private final ChatClient fallbackChatClient;
    private final ArticleMapper articleMapper;
    private final VectorStore vectorStore;

    // sessionId -> message history
    private final ConcurrentHashMap<String, List<Message>> sessionHistory = new ConcurrentHashMap<>();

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

    /**
     * Non-streaming chat - returns complete response with RAG references
     */
    public String chat(String sessionId, String userMessage, List<Map<String, String>> historyList) {
        List<Message> history;
        if (historyList != null) {
            history = parseHistory(historyList);
        } else {
            history = sessionHistory.computeIfAbsent(sessionId, k -> new ArrayList<>());
        }

        // 1. 进行向量检索得到相关上下文段落
        List<Document> similarDocs = new ArrayList<>();
        try {
            similarDocs = vectorStore.similaritySearch(
                    SearchRequest.builder()
                            .query(userMessage)
                            .topK(4)
                            .build()
            );
        } catch (Exception e) {
            log.error("Failed to perform vector similarity search", e);
        }

        StringBuilder context = new StringBuilder();
        Set<String> referencedTitles = new LinkedHashSet<>();
        Set<String> referencedSlugs = new LinkedHashSet<>();

        if (!similarDocs.isEmpty()) {
            context.append("以下是相关的博客文章片段，请你参考这些片段来回答用户问题。如果参考片段中没有包含答案，请根据你掌握的知识进行解答并说明参考资料不足。\n\n");
            for (Document doc : similarDocs) {
                context.append("--- 片段来自文章【").append(doc.getMetadata().get("title")).append("】 ---\n");
                context.append(doc.getText()).append("\n\n");

                String title = (String) doc.getMetadata().get("title");
                String slug = (String) doc.getMetadata().get("slug");
                if (title != null && slug != null) {
                    referencedTitles.add(title);
                    referencedSlugs.add(slug);
                }
            }
        }

        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(buildSystemPrompt(context.toString())));
        messages.addAll(history);
        UserMessage currentUserMsg = new UserMessage(userMessage);
        messages.add(currentUserMsg);

        if (historyList == null) {
            history.add(currentUserMsg);
            trimHistory(history);
        }

        log.debug("Chat request - session: {}, history size: {}, message: {}",
                sessionId, history.size(), userMessage);

        String response = null;
        try {
            response = this.chatClient.prompt()
                    .messages(messages)
                    .call()
                    .content();
        } catch (Exception e) {
            if (this.fallbackChatClient != null) {
                log.warn("Primary chat client failed for session {}, attempting fallback...", sessionId, e);
                try {
                    response = this.fallbackChatClient.prompt()
                            .messages(messages)
                            .call()
                            .content();
                } catch (Exception fallbackEx) {
                    log.error("Fallback chat client also failed for session {}", sessionId, fallbackEx);
                    return "抱歉，主大模型与备用大模型服务均出现错误：" + fallbackEx.getMessage();
                }
            } else {
                log.error("Primary chat client failed and no fallback is configured", e);
                return "抱歉，服务出现错误：" + e.getMessage();
            }
        }

        if (response == null) {
            response = "抱歉，我无法生成回复。";
        }

        // 追加参考文章链接
        if (!referencedSlugs.isEmpty()) {
            StringBuilder refs = new StringBuilder();
            refs.append("\n\n**参考文章：**\n");
            Iterator<String> titleIt = referencedTitles.iterator();
            Iterator<String> slugIt = referencedSlugs.iterator();
            while (titleIt.hasNext() && slugIt.hasNext()) {
                refs.append("- [").append(titleIt.next()).append("](/article/").append(slugIt.next()).append(")\n");
            }
            response += refs.toString();
        }

        if (historyList == null) {
            history.add(new AssistantMessage(response));
            trimHistory(history);
        }
        return response;
    }

    /**
     * SSE streaming chat - emits text chunks as they arrive with RAG references at the end
     */
    public Flux<String> chatStream(String sessionId, String userMessage, List<Map<String, String>> historyList) {
        List<Message> history;
        if (historyList != null) {
            history = parseHistory(historyList);
        } else {
            history = sessionHistory.computeIfAbsent(sessionId, k -> new ArrayList<>());
        }

        // 1. 进行向量检索得到相关上下文段落
        List<Document> similarDocs = new ArrayList<>();
        try {
            similarDocs = vectorStore.similaritySearch(
                    SearchRequest.builder()
                            .query(userMessage)
                            .topK(4)
                            .build()
            );
        } catch (Exception e) {
            log.error("Failed to perform vector similarity search in stream", e);
        }

        StringBuilder context = new StringBuilder();
        Set<String> referencedTitles = new LinkedHashSet<>();
        Set<String> referencedSlugs = new LinkedHashSet<>();

        if (!similarDocs.isEmpty()) {
            context.append("以下是相关的博客文章片段，请你参考这些片段来回答用户问题。如果参考片段中没有包含答案，请根据你掌握的知识进行解答并说明参考资料不足。\n\n");
            for (Document doc : similarDocs) {
                context.append("--- 片段来自文章【").append(doc.getMetadata().get("title")).append("】 ---\n");
                context.append(doc.getText()).append("\n\n");

                String title = (String) doc.getMetadata().get("title");
                String slug = (String) doc.getMetadata().get("slug");
                if (title != null && slug != null) {
                    referencedTitles.add(title);
                    referencedSlugs.add(slug);
                }
            }
        }

        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(buildSystemPrompt(context.toString())));
        messages.addAll(history);
        UserMessage currentUserMsg = new UserMessage(userMessage);
        messages.add(currentUserMsg);

        if (historyList == null) {
            history.add(currentUserMsg);
            trimHistory(history);
        }

        StringBuilder fullResponse = new StringBuilder();

        // 2. 调用流式生成接口并配置备用大模型 fallback
        Flux<String> streamFlux = getStreamFlux(this.chatClient, messages, fullResponse);

        if (this.fallbackChatClient != null) {
            streamFlux = streamFlux.onErrorResume(e -> {
                log.warn("Primary chat stream failed for session {}, attempting fallback...", sessionId, e);
                fullResponse.setLength(0); // 清除主模型已写入的部分以防内容冲突
                return getStreamFlux(this.fallbackChatClient, messages, fullResponse);
            });
        }

        // 3. 在流结束时追加参考文章
        if (!referencedSlugs.isEmpty()) {
            StringBuilder refs = new StringBuilder();
            refs.append("\n\n**参考文章：**\n");
            Iterator<String> titleIt = referencedTitles.iterator();
            Iterator<String> slugIt = referencedSlugs.iterator();
            while (titleIt.hasNext() && slugIt.hasNext()) {
                refs.append("- [").append(titleIt.next()).append("](/article/").append(slugIt.next()).append(")\n");
            }
            String refsStr = refs.toString();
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
                        history.add(new AssistantMessage(complete));
                        trimHistory(history);
                    }
                })
                .doOnError(e -> log.error("Chat stream error for session {}: {}", sessionId, e.getMessage()));
    }

    /**
     * Non-streaming chat about a specific article - loads full text as context
     */
    public String chatArticle(String sessionId, Long articleId, String userMessage, List<Map<String, String>> historyList) {
        List<Message> history;
        if (historyList != null) {
            history = parseHistory(historyList);
        } else {
            history = sessionHistory.computeIfAbsent(sessionId, k -> new ArrayList<>());
        }

        Article article = articleMapper.selectById(articleId);
        String articleContext = "";
        if (article != null) {
            articleContext = "你正在协助用户阅读文章【" + article.getTitle() + "】。以下是该文章的全文内容：\n\n" +
                             "=== 开始 ===\n" +
                             article.getContentMd() + "\n" +
                             "=== 结束 ===\n\n" +
                             "请结合以上文章的全文内容，回答用户的问题。如果回答中涉及文中的具体段落或代码，请进行引用和解释。\n";
        }

        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(buildSystemPrompt(articleContext)));
        messages.addAll(history);
        UserMessage currentUserMsg = new UserMessage(userMessage);
        messages.add(currentUserMsg);

        if (historyList == null) {
            history.add(currentUserMsg);
            trimHistory(history);
        }

        String response = null;
        try {
            response = this.chatClient.prompt()
                    .messages(messages)
                    .call()
                    .content();
        } catch (Exception e) {
            if (this.fallbackChatClient != null) {
                log.warn("Primary article chat failed for session {}, attempting fallback...", sessionId, e);
                try {
                    response = this.fallbackChatClient.prompt()
                            .messages(messages)
                            .call()
                            .content();
                } catch (Exception fallbackEx) {
                    log.error("Fallback article chat failed for session {}", sessionId, fallbackEx);
                    return "抱歉，主大模型与备用大模型服务均出现错误：" + fallbackEx.getMessage();
                }
            } else {
                log.error("Primary article chat failed and no fallback is configured", e);
                return "抱歉，服务出现错误：" + e.getMessage();
            }
        }

        if (response != null && !response.isEmpty() && historyList == null) {
            history.add(new AssistantMessage(response));
            trimHistory(history);
        }
        return response != null ? response : "抱歉，我无法针对此文章生成回复。";
    }

    /**
     * SSE streaming chat about a specific article - loads full text as context
     */
    public Flux<String> chatArticleStream(String sessionId, Long articleId, String userMessage, List<Map<String, String>> historyList) {
        List<Message> history;
        if (historyList != null) {
            history = parseHistory(historyList);
        } else {
            history = sessionHistory.computeIfAbsent(sessionId, k -> new ArrayList<>());
        }

        Article article = articleMapper.selectById(articleId);
        String articleContext = "";
        if (article != null) {
            articleContext = "你正在协助用户阅读文章【" + article.getTitle() + "】。以下是该文章的全文内容：\n\n" +
                             "=== 开始 ===\n" +
                             article.getContentMd() + "\n" +
                             "=== 结束 ===\n\n" +
                             "请结合以上文章的全文内容，回答用户的问题。如果回答中涉及文中的具体段落或代码，请进行引用和解释。\n";
        }

        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(buildSystemPrompt(articleContext)));
        messages.addAll(history);
        UserMessage currentUserMsg = new UserMessage(userMessage);
        messages.add(currentUserMsg);

        if (historyList == null) {
            history.add(currentUserMsg);
            trimHistory(history);
        }

        StringBuilder fullResponse = new StringBuilder();

        Flux<String> streamFlux = getStreamFlux(this.chatClient, messages, fullResponse);

        if (this.fallbackChatClient != null) {
            streamFlux = streamFlux.onErrorResume(e -> {
                log.warn("Primary article chat stream failed for session {}, attempting fallback...", sessionId, e);
                fullResponse.setLength(0);
                return getStreamFlux(this.fallbackChatClient, messages, fullResponse);
            });
        }

        return streamFlux
                .filter(text -> !text.isEmpty())
                .doOnComplete(() -> {
                    String complete = fullResponse.toString();
                    if (!complete.isEmpty() && historyList == null) {
                        history.add(new AssistantMessage(complete));
                        trimHistory(history);
                    }
                })
                .doOnError(e -> log.error("Article chat stream error for session {}: {}", sessionId, e.getMessage()));
    }

    /**
     * Helper to parse frontend history payload into Spring AI Message list
     */
    private List<Message> parseHistory(List<Map<String, String>> historyList) {
        List<Message> messages = new ArrayList<>();
        if (historyList == null) {
            return messages;
        }
        for (Map<String, String> msgMap : historyList) {
            String role = msgMap.get("role");
            String content = msgMap.containsKey("content") ? msgMap.get("content") : msgMap.get("text");
            if (role != null && content != null && !content.trim().isEmpty()) {
                if ("user".equals(role)) {
                    messages.add(new UserMessage(content));
                } else if ("assistant".equals(role)) {
                    messages.add(new AssistantMessage(content));
                } else if ("system".equals(role)) {
                    messages.add(new SystemMessage(content));
                }
            }
        }
        return messages;
    }

    /**
     * Helper to get chat stream Flux
     */
    private Flux<String> getStreamFlux(ChatClient client, List<Message> messages, StringBuilder fullResponse) {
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
     * Build system prompt with context
     */
    private String buildSystemPrompt(String context) {
        StringBuilder sb = new StringBuilder();
        sb.append("你是 EchoGarden 博客的 AI 助手。你可以回答关于博客文章内容、技术问题等。\n");
        sb.append("回答要简洁、友好、有帮助。如果不确定，诚实地说不知道。\n\n");
        if (context != null && !context.isEmpty()) {
            sb.append(context);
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
