package com.echogarden.controller;

import com.echogarden.dto.ArticleSaveRequest;
import com.echogarden.entity.Article;
import com.echogarden.service.ArticleService;
import com.echogarden.service.NotionSyncService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminArticleController {

    private final ArticleService articleService;
    private final NotionSyncService notionSyncService;

    public AdminArticleController(ArticleService articleService, NotionSyncService notionSyncService) {
        this.articleService = articleService;
        this.notionSyncService = notionSyncService;
    }

    @GetMapping("/articles")
    public ResponseEntity<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String channel,
            @RequestParam(defaultValue = "updated") String sort,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(articleService.listAdmin(page, size, status, channel, sort, q));
    }

    @GetMapping("/articles/{id}")
    public ResponseEntity<Article> getById(@PathVariable Long id) {
        return ResponseEntity.ok(articleService.getAdminById(id));
    }

    @PostMapping("/articles")
    public ResponseEntity<Article> create(@Valid @RequestBody ArticleSaveRequest request) {
        return ResponseEntity.ok(articleService.createArticle(request));
    }

    @PutMapping("/articles/{id}")
    public ResponseEntity<Article> update(
            @PathVariable Long id,
            @Valid @RequestBody ArticleSaveRequest request) {
        return ResponseEntity.ok(articleService.updateArticle(id, request));
    }

    @PatchMapping("/articles/{id}/publish")
    public ResponseEntity<Article> togglePublish(@PathVariable Long id) {
        return ResponseEntity.ok(articleService.togglePublish(id));
    }

    @PatchMapping("/articles/{id}/pin")
    public ResponseEntity<Article> togglePin(@PathVariable Long id) {
        return ResponseEntity.ok(articleService.togglePin(id));
    }

    @DeleteMapping("/articles/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return ResponseEntity.ok(Map.of("message", "文章已删除"));
    }

    /**
     * 手动从 Notion 导入旧文章（可选工具，替代定时自动同步）
     */
    @PostMapping("/import/notion")
    public ResponseEntity<Map<String, Object>> importFromNotion(@RequestParam(defaultValue = "false") boolean force) {
        return ResponseEntity.ok(notionSyncService.sync(force));
    }
}
