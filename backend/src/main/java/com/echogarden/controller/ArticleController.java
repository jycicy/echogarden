package com.echogarden.controller;

import com.echogarden.dto.ArticleNavDTO;
import com.echogarden.entity.Article;
import com.echogarden.service.ArticleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 前台公开文章控制器（列表、目录、标签、已发布文章详情全部公开阅读）
 */
@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /**
     * 获取文章摘要列表（支持 channel 频道、分页、标签筛选、关键词搜索，不返回正文）
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "100") int size,
            @RequestParam(required = false) String channel,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(articleService.listPublished(page, size, channel, tag, q));
    }

    /**
     * 获取极轻量文章目录列表（用于文章页侧边抽屉与上下篇导航）
     */
    @GetMapping("/nav")
    public ResponseEntity<List<ArticleNavDTO>> nav() {
        return ResponseEntity.ok(articleService.listNavItems());
    }

    /**
     * 获取所有标签（可按频道过滤）
     */
    @GetMapping("/tags")
    public ResponseEntity<List<String>> getTags(@RequestParam(required = false) String channel) {
        return ResponseEntity.ok(articleService.getAllTags(channel));
    }

    /**
     * 根据 slug 获取已发布文章详情（公开阅读，游客也可访问；草稿仍不可见）
     */
    @GetMapping("/{slug}")
    public ResponseEntity<Article> getBySlug(@PathVariable String slug) {
        Article article = articleService.getPublishedBySlug(slug);
        if (article == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(article);
    }
}
