package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.echogarden.entity.AcgItem;
import com.echogarden.entity.Article;
import com.echogarden.entity.GuestbookMessage;
import com.echogarden.entity.Moment;
import com.echogarden.mapper.AcgItemMapper;
import com.echogarden.mapper.ArticleMapper;
import com.echogarden.mapper.GuestbookMessageMapper;
import com.echogarden.mapper.MomentMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 门户概览聚合服务：把 @Cacheable 下沉到 Service 层（不缓存 ResponseEntity），
 * 并对访客留言输出公开字段视图（绝不包含 email 等敏感信息）。
 */
@Service
public class PortalService {

    private final ArticleService articleService;
    private final ArticleMapper articleMapper;
    private final AcgItemMapper acgItemMapper;
    private final MomentMapper momentMapper;
    private final GuestbookMessageMapper guestbookMapper;

    public PortalService(ArticleService articleService,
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

    @Cacheable("portalOverview")
    public Map<String, Object> getOverview() {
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
        List<GuestbookMessage> rawGuestbook = guestbookMapper.selectList(
                new LambdaQueryWrapper<GuestbookMessage>()
                        .select(
                                GuestbookMessage::getId,
                                GuestbookMessage::getAuthorName,
                                GuestbookMessage::getAuthorAvatar,
                                GuestbookMessage::getIsAdmin,
                                GuestbookMessage::getContent,
                                GuestbookMessage::getMood,
                                GuestbookMessage::getIsPinned,
                                GuestbookMessage::getLikesCount,
                                GuestbookMessage::getCreatedAt
                        )
                        .isNull(GuestbookMessage::getParentId)
                        .orderByDesc(GuestbookMessage::getCreatedAt)
                        .last("LIMIT 2")
        );

        List<Map<String, Object>> recentGuestbook = new ArrayList<>();
        for (GuestbookMessage msg : rawGuestbook) {
            Map<String, Object> dto = new LinkedHashMap<>();
            dto.put("id", msg.getId());
            dto.put("authorName", msg.getAuthorName());
            dto.put("authorAvatar", msg.getAuthorAvatar());
            dto.put("isAdmin", Boolean.TRUE.equals(msg.getIsAdmin()));
            dto.put("content", msg.getContent());
            dto.put("mood", msg.getMood());
            dto.put("isPinned", Boolean.TRUE.equals(msg.getIsPinned()));
            dto.put("likesCount", msg.getLikesCount() != null ? msg.getLikesCount() : 0);
            dto.put("createdAt", msg.getCreatedAt());
            recentGuestbook.add(Collections.unmodifiableMap(dto));
        }

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("devCount", devCount != null ? devCount : 0);
        stats.put("algoCount", algoCount != null ? algoCount : 0);
        stats.put("acgCount", acgCount != null ? acgCount : 0);
        stats.put("momentCount", momentCount != null ? momentCount : 0);
        stats.put("guestbookCount", guestbookCount != null ? guestbookCount : 0);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("stats", Collections.unmodifiableMap(stats));
        resp.put("recentArticles", recentArticlesRes.get("articles"));
        resp.put("recentMoments", recentMoments);
        resp.put("recentAcg", recentAcg);
        resp.put("recentGuestbook", Collections.unmodifiableList(recentGuestbook));
        return Collections.unmodifiableMap(resp);
    }
}
