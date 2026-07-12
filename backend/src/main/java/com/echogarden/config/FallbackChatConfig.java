package com.echogarden.config;

import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.model.SimpleApiKey;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.retry.support.RetryTemplate;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.ai.model.tool.ToolCallingManager;

/**
 * 备用大模型配置类
 */
@Configuration
public class FallbackChatConfig {

    @Value("${fallback.openai.api-key:}")
    private String fallbackApiKey;

    @Value("${fallback.openai.base-url:}")
    private String fallbackBaseUrl;

    @Value("${fallback.openai.chat.options.model:}")
    private String fallbackModel;

    @Bean(name = "fallbackChatClient")
    public ChatClient fallbackChatClient(
            ToolCallingManager toolCallingManager,
            ObjectProvider<ObservationRegistry> observationRegistryProvider) {
        if (fallbackApiKey == null || fallbackApiKey.trim().isEmpty()) {
            return null;
        }

        String baseUrl = (fallbackBaseUrl == null || fallbackBaseUrl.trim().isEmpty()) 
                ? "https://api.openai.com/v1" 
                : fallbackBaseUrl;

        OpenAiApi openAiApi = new OpenAiApi(
            baseUrl,
            new SimpleApiKey(fallbackApiKey),
            new LinkedMultiValueMap<>(),
            "/chat/completions",
            "/embeddings",
            RestClient.builder(),
            WebClient.builder(),
            new DefaultResponseErrorHandler()
        );
        
        OpenAiChatOptions options = OpenAiChatOptions.builder()
            .model(fallbackModel == null || fallbackModel.trim().isEmpty() ? "gpt-4o" : fallbackModel)
            .temperature(0.7)
            .build();

        ObservationRegistry registry = observationRegistryProvider.getIfAvailable(() -> ObservationRegistry.NOOP);

        OpenAiChatModel chatModel = new OpenAiChatModel(
            openAiApi, 
            options, 
            toolCallingManager, 
            new RetryTemplate(), 
            registry
        );
        return ChatClient.builder(chatModel).build();
    }
}
