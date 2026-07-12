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

    @Value("${dashscope.api-key:}")
    private String apiKey;

    @Bean
    public EmbeddingModel embeddingModel() {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException("DashScope API Key is not configured. Please set the DASHSCOPE_API_KEY environment variable.");
        }
        
        OpenAiApi openAiApi = new OpenAiApi(
            "https://dashscope.aliyuncs.com/compatible-mode/v1",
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
                .model("text-embedding-v3")
                .dimensions(1024)
                .build()
        );
    }
}
