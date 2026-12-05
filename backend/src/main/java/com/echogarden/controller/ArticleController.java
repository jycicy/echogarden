package com.echogarden.controller;

import com.echogarden.dto.ArticleNavDTO;
import com.echogarden.entity.Article;
import com.echogarden.security.JwtUtil;
import com.echogarden.service.ArticleService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 前台公开文章控制器（列表/目录/标签公开，文章详情需登录访问）
 */
@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;
    private final JwtUtil jwtUtil;

    public ArticleController(ArticleService articleService, JwtUtil jwtUtil) {
        this.articleService = articleService;
        this.jwtUtil = jwtUtil;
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
     * 根据 slug 获取文章详情（需登录后查看）
     */
    @GetMapping("/{slug}")
    public ResponseEntity<?> getBySlug(@PathVariable String slug, HttpServletRequest request) {
        JwtUtil.Claims claims = jwtUtil.extractFromAuthorizationHeader(request.getHeader("Authorization"));
        if (claims == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "请先登录后查看笔记详情"));
        }

        Article article = articleService.getPublishedBySlug(slug);
        if (article == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(article);
    }
}
