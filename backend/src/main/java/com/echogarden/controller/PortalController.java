package com.echogarden.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.echogarden.entity.AcgItem;
import com.echogarden.entity.Article;
import com.echogarden.entity.GuestbookMessage;
import com.echogarden.entity.Moment;
import com.echogarden.mapper.AcgItemMapper;
import com.echogarden.mapper.ArticleMapper;
import com.echogarden.mapper.GuestbookMessageMapper;
import com.echogarden.mapper.MomentMapper;
import com.echogarden.service.ArticleService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 首页门户聚合接口（返回精简统计 + 精选内容缩影）
 */
@RestController
@RequestMapping("/api/portal")
public class PortalController {

    private final ArticleService articleService;
    private final ArticleMapper articleMapper;
    private final AcgItemMapper acgItemMapper;
    private final MomentMapper momentMapper;
    private final GuestbookMessageMapper guestbookMapper;

    public PortalController(
            ArticleService articleService,
            ArticleMapper articleMapper,
            AcgItemMapper acgItemMapper,
            MomentMapper momentMapper,
            GuestbookMessageMapper guestbookMapper) {
        this.articleService = articleService;
        this.articleMapper = articleMapper;
        this.acgItemMapper = acgItemMapper;
        this.momentMapper = momentMapper;
        this.guestbookMapper = guestbookMapper;
    }

    @GetMapping("/overview")
    @Cacheable("portalOverview")
    public ResponseEntity<Map<String, Object>> overview() {
        Map<String, Object> recentArticlesRes = articleService.listPublished(1, 4, null, null, null);

        Long devCount = articleMapper.selectCount(new LambdaQueryWrapper<Article>()
                .eq(Article::getIsPublished, true).eq(Article::getChannel, "dev"));
        Long algoCount = articleMapper.selectCount(new LambdaQueryWrapper<Article>()
                .eq(Article::getIsPublished, true).eq(Article::getChannel, "algo"));
        Long acgCount = acgItemMapper.selectCount(null);
        Long momentCount = momentMapper.selectCount(null);
        Long guestbookCount = guestbookMapper.selectCount(null);

        List<Moment> recentMoments = momentMapper.selectList(
                new LambdaQueryWrapper<Moment>()
                        .orderByDesc(Moment::getIsPinned)
                        .orderByDesc(Moment::getCreatedAt)
                        .last("LIMIT 2")
        );
        List<AcgItem> recentAcg = acgItemMapper.selectList(
                new LambdaQueryWrapper<AcgItem>()
                        .orderByDesc(AcgItem::getIsFeatured)
                        .orderByDesc(AcgItem::getCreatedAt)
                        .last("LIMIT 3")
        );
        List<GuestbookMessage> recentGuestbook = guestbookMapper.selectList(
                new LambdaQueryWrapper<GuestbookMessage>()
                        .isNull(GuestbookMessage::getParentId)
                        .orderByDesc(GuestbookMessage::getCreatedAt)
                        .last("LIMIT 2")
        );

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("devCount", devCount != null ? devCount : 0);
        stats.put("algoCount", algoCount != null ? algoCount : 0);
        stats.put("acgCount", acgCount != null ? acgCount : 0);
        stats.put("momentCount", momentCount != null ? momentCount : 0);
        stats.put("guestbookCount", guestbookCount != null ? guestbookCount : 0);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("stats", stats);
        resp.put("recentArticles", recentArticlesRes.get("articles"));
        resp.put("recentMoments", recentMoments);
        resp.put("recentAcg", recentAcg);
        resp.put("recentGuestbook", recentGuestbook);
        return ResponseEntity.ok(resp);
    }
}
