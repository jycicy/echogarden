package com.echogarden.controller;

import com.echogarden.client.NotionClient;
import com.echogarden.service.NotionSyncService;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 同步控制器
 */
@RestController
@RequestMapping("/api/sync")
public class SyncController {

    private static final Logger log = LoggerFactory.getLogger(SyncController.class);

    private final NotionSyncService notionSyncService;
    private final NotionClient notionClient;

    @Value("${notion.database-id:}")
    private String databaseId;

    public SyncController(NotionSyncService notionSyncService, NotionClient notionClient) {
        this.notionSyncService = notionSyncService;
        this.notionClient = notionClient;
    }

    /**
     * 手动触发同步
     */
    @PostMapping("/notion")
    public ResponseEntity<Map<String, Object>> syncNotion(@RequestParam(defaultValue = "false") boolean force) {
        try {
            Map<String, Object> result = notionSyncService.sync(force);
            return ResponseEntity.ok(result);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage(),
                    "hint", "Please configure notion.database-id in application.yml"
            ));
        } catch (Exception e) {
            log.error("Sync failed", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", "Sync failed: " + e.getMessage()
            ));
        }
    }

    /**
     * 搜索 Notion 数据库
     */
    @GetMapping("/notion/search")
    public ResponseEntity<Map<String, Object>> searchDatabase(@RequestParam String query) {
        try {
            JsonNode result = notionClient.searchDatabase(query);
            return ResponseEntity.ok(Map.of("data", result));
        } catch (Exception e) {
            log.error("Search failed", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", "Search failed: " + e.getMessage()
            ));
        }
    }

    /**
     * 获取数据库信息
     */
    @GetMapping("/notion/database/{databaseId}")
    public ResponseEntity<Map<String, Object>> getDatabase(@PathVariable String databaseId) {
        try {
            JsonNode result = notionClient.getDatabase(databaseId);
            return ResponseEntity.ok(Map.of("data", result));
        } catch (Exception e) {
            log.error("Get database failed", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", "Get database failed: " + e.getMessage()
            ));
        }
    }
}
