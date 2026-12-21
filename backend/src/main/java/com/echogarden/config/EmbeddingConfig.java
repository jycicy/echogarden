package com.echogarden.config;

import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.model.SimpleApiKey;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmbeddingConfig {

    @Value("${embedding.api-key:}")
    private String apiKey;

    @Value("${embedding.base-url:https://api.siliconflow.cn/v1}")
    private String baseUrl;

    @Value("${embedding.model:BAAI/bge-m3}")
    private String model;

    @Bean
    public EmbeddingModel embeddingModel() {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException("Embedding API Key is not configured. Please set the EMBEDDING_API_KEY environment variable.");
        }
        
        OpenAiApi openAiApi = new OpenAiApi(
            baseUrl,
            new SimpleApiKey(apiKey),
            new LinkedMultiValueMap<>(),
            "/chat/completions",
            "/embeddings",
            RestClient.builder(),
            WebClient.builder(),
            new DefaultResponseErrorHandler()
        );
        
        return new OpenAiEmbeddingModel(
            openAiApi,
            MetadataMode.EMBED,
            OpenAiEmbeddingOptions.builder()
                .model(model)
                .build()
        );
    }
}
