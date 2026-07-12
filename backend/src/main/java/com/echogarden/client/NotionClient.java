package com.echogarden.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.io.HttpClientConnectionManager;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactoryBuilder;
import org.apache.hc.client5.http.ssl.TrustAllStrategy;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.ssl.SSLContexts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.SSLContext;
import java.util.HashMap;
import java.util.Map;

/**
 * Notion API 客户端
 */
@Component
public class NotionClient {

    private static final Logger log = LoggerFactory.getLogger(NotionClient.class);

    @Value("${notion.api-token:}")
    private String apiToken;

    @Value("${notion.api-version:2022-06-28}")
    private String apiVersion;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final CloseableHttpClient httpClient;

    private static final String NOTION_API_URL = "https://api.notion.com/v1";

    public NotionClient() {
        this.restTemplate = new RestTemplate();
        CloseableHttpClient client;
        try {
            SSLContext sslContext = SSLContexts.custom()
                    .loadTrustMaterial(null, TrustAllStrategy.INSTANCE)
                    .build();
            HttpClientConnectionManager connectionManager = PoolingHttpClientConnectionManagerBuilder.create()
                    .setSSLSocketFactory(SSLConnectionSocketFactoryBuilder.create()
                            .setSslContext(sslContext)
                            .build())
                    .build();
            client = HttpClients.custom()
                    .setConnectionManager(connectionManager)
                    .build();
        } catch (Exception e) {
            log.warn("Failed to create custom HttpClient, falling back to default", e);
            client = HttpClients.createDefault();
        }
        this.httpClient = client;
    }

    /**
     * 查询数据库
     */
    public JsonNode queryDatabase(String databaseId, String startCursor) {
        String url = NOTION_API_URL + "/databases/" + databaseId + "/query";

        Map<String, Object> body = new HashMap<>();
        if (startCursor != null) {
            body.put("start_cursor", startCursor);
        }

        try {
            String jsonBody = objectMapper.writeValueAsString(body);
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Authorization", "Bearer " + apiToken);
            httpPost.setHeader("Notion-Version", apiVersion);
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setEntity(new StringEntity(jsonBody, ContentType.APPLICATION_JSON));

            String responseBody = httpClient.execute(httpPost, response -> {
                return EntityUtils.toString(response.getEntity());
            });

            return objectMapper.readTree(responseBody);
        } catch (Exception e) {
            log.error("Failed to query Notion database: {}", e.getMessage());
            throw new RuntimeException("Notion API query failed", e);
        }
    }

    /**
     * 获取页面内容（Block Children），支持分页
     */
    public JsonNode getPageContent(String pageId, String startCursor) {
        StringBuilder urlBuilder = new StringBuilder(NOTION_API_URL + "/blocks/" + pageId + "/children");
        if (startCursor != null) {
            urlBuilder.append("?start_cursor=").append(startCursor);
        }

        try {
            org.apache.hc.client5.http.classic.methods.HttpGet httpGet = new org.apache.hc.client5.http.classic.methods.HttpGet(urlBuilder.toString());
            httpGet.setHeader("Authorization", "Bearer " + apiToken);
            httpGet.setHeader("Notion-Version", apiVersion);

            String responseBody = httpClient.execute(httpGet, response -> {
                return EntityUtils.toString(response.getEntity());
            });

            return objectMapper.readTree(responseBody);
        } catch (Exception e) {
            log.error("Failed to get Notion page content: {}", e.getMessage());
            throw new RuntimeException("Notion API get page content failed", e);
        }
    }

    /**
     * 获取数据库信息
     */
    public JsonNode getDatabase(String databaseId) {
        String url = NOTION_API_URL + "/databases/" + databaseId;

        try {
            org.apache.hc.client5.http.classic.methods.HttpGet httpGet = new org.apache.hc.client5.http.classic.methods.HttpGet(url);
            httpGet.setHeader("Authorization", "Bearer " + apiToken);
            httpGet.setHeader("Notion-Version", apiVersion);

            String responseBody = httpClient.execute(httpGet, response -> {
                return EntityUtils.toString(response.getEntity());
            });

            return objectMapper.readTree(responseBody);
        } catch (Exception e) {
            log.error("Failed to get Notion database: {}", e.getMessage());
            throw new RuntimeException("Notion API get database failed", e);
        }
    }

    /**
     * 搜索数据库
     */
    public JsonNode searchDatabase(String title) {
        String url = NOTION_API_URL + "/search";

        try {
            Map<String, Object> body = Map.of(
                    "query", title,
                    "filter", Map.of("value", "database", "property", "object")
            );
            String jsonBody = objectMapper.writeValueAsString(body);

            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Authorization", "Bearer " + apiToken);
            httpPost.setHeader("Notion-Version", apiVersion);
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setEntity(new StringEntity(jsonBody, ContentType.APPLICATION_JSON));

            String responseBody = httpClient.execute(httpPost, response -> {
                return EntityUtils.toString(response.getEntity());
            });

            return objectMapper.readTree(responseBody);
        } catch (Exception e) {
            log.error("Failed to search Notion database: {}", e.getMessage());
            throw new RuntimeException("Notion API search failed", e);
        }
    }
}
