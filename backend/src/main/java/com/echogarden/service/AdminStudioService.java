package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echogarden.dto.ArticleSummaryDTO;
import com.echogarden.entity.Article;
import com.echogarden.entity.ArticleComment;
import com.echogarden.entity.BlogUser;
import com.echogarden.entity.ContentLike;
import com.echogarden.entity.GuestbookMessage;
import com.echogarden.mapper.*;
import com.echogarden.storage.MediaStorageProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * EchoStudio 后台聚合概览与用户管理服务。
 */
@Service
public class AdminStudioService {

    private final ArticleMapper articleMapper;
    private final ArticleCommentMapper articleCommentMapper;
    private final BlogUserMapper blogUserMapper;
    private final GuestbookMessageMapper guestbookMessageMapper;
    private final ContentLikeMapper contentLikeMapper;
    private final MediaAssetMapper mediaAssetMapper;
    private final MomentMapper momentMapper;
    private final AcgItemMapper acgItemMapper;
    private final ArticleService articleService;
    private final AdminAuthService adminAuthService;
    private final MediaStorageProvider storageProvider;

    public AdminStudioService(
            ArticleMapper articleMapper,
            ArticleCommentMapper articleCommentMapper,
            BlogUserMapper blogUserMapper,
            GuestbookMessageMapper guestbookMessageMapper,
            ContentLikeMapper contentLikeMapper,
            MediaAssetMapper mediaAssetMapper,
            MomentMapper momentMapper,
            AcgItemMapper acgItemMapper,
            ArticleService articleService,
            AdminAuthService adminAuthService,
            MediaStorageProvider storageProvider) {
        this.articleMapper = articleMapper;
        this.articleCommentMapper = articleCommentMapper;
        this.blogUserMapper = blogUserMapper;
        this.guestbookMessageMapper = guestbookMessageMapper;
        this.contentLikeMapper = contentLikeMapper;
        this.mediaAssetMapper = mediaAssetMapper;
        this.momentMapper = momentMapper;
        this.acgItemMapper = acgItemMapper;
        this.articleService = articleService;
        this.adminAuthService = adminAuthService;
        this.storageProvider = storageProvider;
    }

    public Map<String, Object> getOverview() {
        List<Article> allArticles = articleMapper.selectList(
                new LambdaQueryWrapper<Article>()
                        .select(
                                Article::getId,
                                Article::getTitle,
                                Article::getSlug,
                                Article::getSummary,
                                Article::getCoverImage,
                                Article::getChannel,
                                Article::getTags,
                                Article::getViewCount,
                                Article::getLikesCount,
                                Article::getIsPublished,
                                Article::getIsPinned,
                                Article::getStatus,
                                Article::getSource,
                                Article::getWordCount,
                                Article::getReadingTime,
                                Article::getPublishedAt,
                                Article::getCreatedAt,
                                Article::getUpdatedAt
                        )
                        .orderByDesc(Article::getViewCount)
                        .orderByDesc(Article::getUpdatedAt)
        );

        long publishedArticles = 0;
        long totalViews = 0;
        long totalArticleLikes = 0;
        for (Article a : allArticles) {
            if (Boolean.TRUE.equals(a.getIsPublished())) {
                publishedArticles++;
            }
            totalViews += a.getViewCount() != null ? a.getViewCount() : 0L;
            totalArticleLikes += a.getLikesCount() != null ? a.getLikesCount() : 0L;
        }
        long draftArticles = allArticles.size() - publishedArticles;

        List<ArticleSummaryDTO> topArticles = allArticles.stream()
                .limit(5)
                .map(ArticleSummaryDTO::from)
                .toList();
        articleService.attachCommentCounts(topArticles);

        long totalComments = countOrZero(articleCommentMapper.selectCount(
                new LambdaQueryWrapper<ArticleComment>()
                        .and(w -> w.isNull(ArticleComment::getStatus).or().ne(ArticleComment::getStatus, "HIDDEN"))
        ));

        long totalUsers = countOrZero(blogUserMapper.selectCount(null));
        long disabledUsers = countOrZero(blogUserMapper.selectCount(
                new LambdaQueryWrapper<BlogUser>().eq(BlogUser::getStatus, "DISABLED")
        ));
        long activeUsers = Math.max(0L, totalUsers - disabledUsers);

        List<BlogUser> recentUserEntities = blogUserMapper.selectList(
                new LambdaQueryWrapper<BlogUser>()
                        .orderByDesc(BlogUser::getCreatedAt)
                        .last("LIMIT 5")
        );
        List<Map<String, Object>> recentUsers = recentUserEntities.stream()
                .map(this::toSafeUserView)
                .toList();

        Map<String, Object> kpis = new LinkedHashMap<>();
        kpis.put("totalArticles", allArticles.size());
        kpis.put("publishedArticles", publishedArticles);
        kpis.put("draftArticles", draftArticles);
        kpis.put("totalViews", totalViews);
        kpis.put("totalArticleLikes", totalArticleLikes);
        kpis.put("totalComments", totalComments);
        kpis.put("totalUsers", totalUsers);
        kpis.put("activeUsers", activeUsers);
        kpis.put("disabledUsers", disabledUsers);
        kpis.put("totalMedia", countOrZero(mediaAssetMapper.selectCount(null)));
        kpis.put("totalMoments", countOrZero(momentMapper.selectCount(null)));
        kpis.put("totalGuestbook", countOrZero(guestbookMessageMapper.selectCount(null)));
        kpis.put("totalAcg", countOrZero(acgItemMapper.selectCount(null)));

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("kpis", kpis);
        resp.put("storageType", storageProvider.getStorageType());
        resp.put("publicBaseUrl", storageProvider.publicBaseUrl());
        if (storageProvider.fallbackReason() != null) {
            resp.put("storageWarning", storageProvider.fallbackReason());
        }
        resp.put("topArticles", topArticles);
        resp.put("recentUsers", recentUsers);
        return resp;
    }

    public Map<String, Object> listUsers(int page, int size, String q, String role, String status) {
        int safePage = ArticleService.clampPage(page);
        int safeSize = ArticleService.clampSize(size, 100);
        Page<BlogUser> pageParam = new Page<>(safePage, safeSize);

        LambdaQueryWrapper<BlogUser> wrapper = new LambdaQueryWrapper<BlogUser>()
                .orderByDesc(BlogUser::getCreatedAt)
                .orderByDesc(BlogUser::getId);

        if (role != null && !role.isBlank() && !"ALL".equalsIgnoreCase(role.trim())) {
            wrapper.eq(BlogUser::getRole, role.trim().toUpperCase(Locale.ROOT));
        }

        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status.trim())) {
            String st = status.trim().toUpperCase(Locale.ROOT);
            if ("ACTIVE".equals(st)) {
                wrapper.and(w -> w.isNull(BlogUser::getStatus).or().eq(BlogUser::getStatus, "ACTIVE"));
            } else {
                wrapper.eq(BlogUser::getStatus, st);
            }
        }

        if (q != null && !q.isBlank()) {
            String pattern = "%" + q.trim() + "%";
            wrapper.and(w -> w.apply("username ILIKE {0}", pattern)
                    .or().apply("display_name ILIKE {0}", pattern)
                    .or().apply("email ILIKE {0}", pattern));
        }

        IPage<BlogUser> result = blogUserMapper.selectPage(pageParam, wrapper);
        List<BlogUser> records = result.getRecords();
        List<Long> userIds = records.stream().map(BlogUser::getId).filter(Objects::nonNull).toList();

        Map<Long, Integer> commentCounts = countCommentsByUser(userIds);
        Map<Long, Integer> guestbookCounts = countGuestbookByUser(userIds);
        Map<Long, Integer> likeCounts = countLikesByUser(userIds);

        List<Map<String, Object>> users = new ArrayList<>(records.size());
        for (BlogUser u : records) {
            Map<String, Object> row = toSafeUserView(u);
            row.put("commentCount", commentCounts.getOrDefault(u.getId(), 0));
            row.put("guestbookCount", guestbookCounts.getOrDefault(u.getId(), 0));
            row.put("likesCount", likeCounts.getOrDefault(u.getId(), 0));
            users.add(row);
        }

        long totalUsers = countOrZero(blogUserMapper.selectCount(null));
        long disabledUsers = countOrZero(blogUserMapper.selectCount(
                new LambdaQueryWrapper<BlogUser>().eq(BlogUser::getStatus, "DISABLED")
        ));
        long adminCount = countOrZero(blogUserMapper.selectCount(
                new LambdaQueryWrapper<BlogUser>().eq(BlogUser::getRole, "ADMIN")
        ));

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalUsers", totalUsers);
        summary.put("activeUsers", Math.max(0L, totalUsers - disabledUsers));
        summary.put("disabledUsers", disabledUsers);
        summary.put("adminCount", adminCount);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("users", users);
        resp.put("total", result.getTotal());
        resp.put("pages", result.getPages());
        resp.put("current", result.getCurrent());
        resp.put("summary", summary);
        return resp;
    }

    @Transactional
    public Map<String, Object> updateUserStatus(Long targetId, Long operatorId, String status) {
        if (Objects.equals(targetId, operatorId)) {
            throw new IllegalArgumentException("不能修改当前登录管理员自己的状态");
        }
        BlogUser target = requireUser(targetId);
        String nextStatus = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
        if (!"ACTIVE".equals(nextStatus) && !"DISABLED".equals(nextStatus)) {
            throw new IllegalArgumentException("状态仅支持 ACTIVE 或 DISABLED");
        }
        if ("DISABLED".equals(nextStatus) && "ADMIN".equalsIgnoreCase(target.getRole())) {
            long activeAdmins = countOrZero(blogUserMapper.selectCount(
                    new LambdaQueryWrapper<BlogUser>()
                            .eq(BlogUser::getRole, "ADMIN")
                            .and(w -> w.isNull(BlogUser::getStatus).or().ne(BlogUser::getStatus, "DISABLED"))
            ));
            if (activeAdmins <= 1) {
                throw new IllegalArgumentException("至少需要保留一个启用状态的管理员账号");
            }
        }
        target.setStatus(nextStatus);
        blogUserMapper.updateById(target);
        return toSafeUserView(target);
    }

    @Transactional
    public Map<String, Object> updateUserRole(Long targetId, Long operatorId, String role) {
        if (Objects.equals(targetId, operatorId)) {
            throw new IllegalArgumentException("不能修改当前登录管理员自己的角色");
        }
        BlogUser target = requireUser(targetId);
        String nextRole = role == null ? "" : role.trim().toUpperCase(Locale.ROOT);
        if (!"ADMIN".equals(nextRole) && !"USER".equals(nextRole)) {
            throw new IllegalArgumentException("角色仅支持 ADMIN 或 USER");
        }
        if ("USER".equals(nextRole) && "ADMIN".equalsIgnoreCase(target.getRole())) {
            long adminCount = countOrZero(blogUserMapper.selectCount(
                    new LambdaQueryWrapper<BlogUser>().eq(BlogUser::getRole, "ADMIN")
            ));
            if (adminCount <= 1) {
                throw new IllegalArgumentException("至少需要保留一个管理员账号");
            }
        }
        target.setRole(nextRole);
        blogUserMapper.updateById(target);
        return toSafeUserView(target);
    }

    @Transactional
    public void deleteUser(Long targetId, Long operatorId) {
        if (Objects.equals(targetId, operatorId)) {
            throw new IllegalArgumentException("不能删除当前登录的管理员账号");
        }
        BlogUser target = requireUser(targetId);
        if ("ADMIN".equalsIgnoreCase(target.getRole())) {
            throw new IllegalArgumentException("请先将该账号降级为普通用户后再删除");
        }
        blogUserMapper.deleteById(targetId);
    }

    private BlogUser requireUser(Long id) {
        BlogUser user = id != null ? blogUserMapper.selectById(id) : null;
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return user;
    }

    private Map<String, Object> toSafeUserView(BlogUser user) {
        Map<String, Object> map = adminAuthService.toUserMap(user);
        map.put("lastLoginAt", user.getLastLoginAt());
        map.put("createdAt", user.getCreatedAt());
        return map;
    }

    private Map<Long, Integer> countCommentsByUser(List<Long> userIds) {
        Map<Long, Integer> counts = new HashMap<>();
        if (userIds.isEmpty()) return counts;
        List<ArticleComment> rows = articleCommentMapper.selectList(
                new LambdaQueryWrapper<ArticleComment>()
                        .select(ArticleComment::getUserId)
                        .in(ArticleComment::getUserId, userIds)
                        .and(w -> w.isNull(ArticleComment::getStatus).or().ne(ArticleComment::getStatus, "HIDDEN"))
        );
        for (ArticleComment row : rows) {
            if (row.getUserId() != null) counts.merge(row.getUserId(), 1, Integer::sum);
        }
        return counts;
    }

    private Map<Long, Integer> countGuestbookByUser(List<Long> userIds) {
        Map<Long, Integer> counts = new HashMap<>();
        if (userIds.isEmpty()) return counts;
        List<GuestbookMessage> rows = guestbookMessageMapper.selectList(
                new LambdaQueryWrapper<GuestbookMessage>()
                        .select(GuestbookMessage::getUserId)
                        .in(GuestbookMessage::getUserId, userIds)
        );
        for (GuestbookMessage row : rows) {
            if (row.getUserId() != null) counts.merge(row.getUserId(), 1, Integer::sum);
        }
        return counts;
    }

    private Map<Long, Integer> countLikesByUser(List<Long> userIds) {
        Map<Long, Integer> counts = new HashMap<>();
        if (userIds.isEmpty()) return counts;
        List<ContentLike> rows = contentLikeMapper.selectList(
                new LambdaQueryWrapper<ContentLike>()
                        .select(ContentLike::getUserId)
                        .in(ContentLike::getUserId, userIds)
        );
        for (ContentLike row : rows) {
            if (row.getUserId() != null) counts.merge(row.getUserId(), 1, Integer::sum);
        }
        return counts;
    }

    private long countOrZero(Long val) {
        return val != null ? val : 0L;
    }
}
