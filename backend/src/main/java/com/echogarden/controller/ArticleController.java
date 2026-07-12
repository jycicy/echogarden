package com.echogarden.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echogarden.entity.Article;
import com.echogarden.mapper.ArticleMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 文章控制器
 */
@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleMapper articleMapper;

    public ArticleController(ArticleMapper articleMapper) {
        this.articleMapper = articleMapper;
    }

    /**
     * 获取文章列表（分页）
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "100") int size,
            @RequestParam(required = false) String tag) {

        Page<Article> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<Article>()
                .eq(Article::getIsPublished, true)
                .orderByDesc(Article::getCreatedAt);

        if (tag != null && !tag.isEmpty() && !tag.equals("全部")) {
            wrapper.apply("{0} = ANY(tags)", tag);
        }

        IPage<Article> result = articleMapper.selectPage(pageParam, wrapper);

        Map<String, Object> response = new HashMap<>();
        response.put("articles", result.getRecords());
        response.put("total", result.getTotal());
        response.put("pages", result.getPages());
        response.put("current", result.getCurrent());

        return ResponseEntity.ok(response);
    }

    /**
     * 根据 slug 获取文章
     */
    @GetMapping("/{slug}")
    public ResponseEntity<Article> getBySlug(@PathVariable String slug) {
        Article article = articleMapper.selectOne(
                new LambdaQueryWrapper<Article>()
                        .eq(Article::getSlug, slug)
                        .eq(Article::getIsPublished, true));

        if (article == null) {
            return ResponseEntity.notFound().build();
        }

        // 增加阅读量
        article.setViewCount(article.getViewCount() + 1);
        articleMapper.updateById(article);

        return ResponseEntity.ok(article);
    }

    /**
     * 获取所有标签
     */
    @GetMapping("/tags")
    public ResponseEntity<List<String>> getTags() {
        List<Article> articles = articleMapper.selectList(
                new LambdaQueryWrapper<Article>()
                        .select(Article::getTags)
                        .eq(Article::getIsPublished, true));

        Set<String> tags = new TreeSet<>();
        for (Article article : articles) {
            if (article.getTags() != null) {
                tags.addAll(Arrays.asList(article.getTags()));
            }
        }

        List<String> result = new ArrayList<>();
        result.add("全部");
        result.addAll(tags);

        return ResponseEntity.ok(result);
    }
}
