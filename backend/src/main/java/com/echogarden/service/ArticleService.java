package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echogarden.dto.ArticleDetailDTO;
import com.echogarden.dto.ArticleNavDTO;
import com.echogarden.dto.ArticleSaveRequest;
import com.echogarden.dto.ArticleSummaryDTO;
import com.echogarden.entity.Article;
import com.echogarden.entity.ArticleComment;
import com.echogarden.mapper.ArticleCommentMapper;
import com.echogarden.mapper.ArticleMapper;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.OffsetDateTime;
import java.util.*;

@Service
public class ArticleService {

    private static final Set<String> RESERVED_SLUGS = Set.of("nav", "tags");
    private static final int MAX_SLUG_LEN = 200;

    private final ArticleMapper articleMapper;
    private final ArticleCommentMapper articleCommentMapper;
    private final ContentLikeService contentLikeService;
    private final VectorIndexService vectorIndexService;
    private final MediaService mediaService;
    private final CacheManager cacheManager;

    public ArticleService(ArticleMapper articleMapper, ArticleCommentMapper articleCommentMapper,
                          ContentLikeService contentLikeService, VectorIndexService vectorIndexService,
                          MediaService mediaService, CacheManager cacheManager) {
        this.articleMapper = articleMapper;
        this.articleCommentMapper = articleCommentMapper;
        this.contentLikeService = contentLikeService;
        this.vectorIndexService = vectorIndexService;
        this.mediaService = mediaService;
        this.cacheManager = cacheManager;
    }

    /**
     * 前台文章列表（只查询摘要字段，剥离正文 contentMd / contentJson，支持按 channel 筛选）。
     * 搜索词 query 非空时不缓存，防止随机关键词打爆 Caffeine 缓存淘汰热页。
     */
    @Cacheable(
            value = "articleList",
            key = "T(com.echogarden.service.ArticleService).clampPage(#page) + '|' + T(com.echogarden.service.ArticleService).clampSize(#size, 100) + '|' + (#channel != null ? #channel.trim().toLowerCase() : '') + '|' + (#tag != null ? #tag.trim() : '')",
            condition = "#query == null || #query.isBlank()"
    )
    public Map<String, Object> listPublished(int page, int size, String channel, String tag, String query) {
        Page<Article> pageParam = new Page<>(clampPage(page), clampSize(size, 100));
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<Article>()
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
                .eq(Article::getIsPublished, true)
                .orderByDesc(Article::getIsPinned)
                .orderByDesc(Article::getPublishedAt)
                .orderByDesc(Article::getCreatedAt);

        if (channel != null && !channel.isBlank() && !"all".equalsIgnoreCase(channel.trim())) {
            wrapper.eq(Article::getChannel, channel.trim().toLowerCase());
        }

        if (tag != null && !tag.isBlank() && !"全部".equals(tag.trim())) {
            // Use @> operator so PostgreSQL can actually leverage the GIN index idx_article_tags.
            wrapper.apply("tags @> ARRAY[{0}]::varchar[]", tag.trim());
        }

        if (query != null && !query.isBlank()) {
            String q = "%" + escapeLike(query.trim()) + "%";
            wrapper.and(w -> w.apply("title ILIKE {0} ESCAPE '\\'", q).or().apply("summary ILIKE {0} ESCAPE '\\'", q));
        }

        IPage<Article> result = articleMapper.selectPage(pageParam, wrapper);
        List<ArticleSummaryDTO> summaries = result.getRecords().stream()
                .map(ArticleSummaryDTO::from)
                .toList();

        Map<String, Object> response = new HashMap<>();
        response.put("articles", summaries);
        response.put("total", result.getTotal());
        response.put("pages", result.getPages());
        response.put("current", result.getCurrent());
        return response;
    }

    /**
     * 文章详情页左侧目录与上下篇导航所需的极轻量列表
     */
    @Cacheable("articleNav")
    public List<ArticleNavDTO> listNavItems() {
        List<Article> rows = articleMapper.selectList(
                new LambdaQueryWrapper<Article>()
                        .select(Article::getId, Article::getTitle, Article::getSlug, Article::getPublishedAt, Article::getCreatedAt)
                        .eq(Article::getIsPublished, true)
                        .orderByAsc(Article::getPublishedAt)
                        .orderByAsc(Article::getCreatedAt)
        );
        return rows.stream().map(ArticleNavDTO::from).toList();
    }

    /**
     * 获取已发布文章详情（公开 DTO）。
     * countView 时原子自增浏览量并返回自增后的准确值（UPDATE ... RETURNING）；
     * 不计数时（HEAD）直查当前值。缓存实体只读不改，避免并发下计数串扰。
     */
    public ArticleDetailDTO getPublishedBySlug(String slug, boolean countView) {
        return getPublishedBySlug(slug, countView, null);
    }

    public ArticleDetailDTO getPublishedBySlug(String slug, boolean countView, Long userId) {
        Article cached = getCachedPublishedArticle(slug);
        if (cached == null) {
            return null;
        }
        Map<String, Object> stats = countView
                ? articleMapper.incrementViewCountAndGetStats(cached.getId())
                : articleMapper.selectStats(cached.getId());
        int viewCount = extractInt(stats, "view_count", cached.getViewCount() != null ? cached.getViewCount() : 0);
        int likesCount = extractInt(stats, "likes_count", cached.getLikesCount() != null ? cached.getLikesCount() : 0);
        boolean liked = userId != null && contentLikeService
                .likedIds(userId, ContentLikeService.TYPE_ARTICLE, List.of(cached.getId()))
                .contains(cached.getId());
        return ArticleDetailDTO.from(cached, viewCount, likesCount, liked);
    }

    @Caching(evict = {
            @CacheEvict(value = "articleList", allEntries = true),
            @CacheEvict(value = "portalOverview", allEntries = true)
    })
    public Map<String, Object> toggleLike(String slug, Long userId) {
        Article article = getCachedPublishedArticle(slug);
        if (article == null) {
            throw new IllegalArgumentException("文章不存在或未发布");
        }
        return contentLikeService.toggle(userId, ContentLikeService.TYPE_ARTICLE, article.getId());
    }

    /**
     * 通过 CacheManager 直接读写缓存，彻底修复同类自调用绕过 Spring AOP @Cacheable 代理的 bug。
     */
    public Article getCachedPublishedArticle(String slug) {
        if (slug == null || slug.isBlank()) {
            return null;
        }
        Cache cache = cacheManager != null ? cacheManager.getCache("articleDetail") : null;
        if (cache != null) {
            Article cached = cache.get(slug, Article.class);
            if (cached != null) {
                return cached;
            }
        }
        Article article = articleMapper.selectOne(
                new LambdaQueryWrapper<Article>()
                        .eq(Article::getSlug, slug)
                        .eq(Article::getIsPublished, true)
        );
        if (article != null && cache != null) {
            cache.put(slug, article);
        }
        return article;
    }

    private int extractInt(Map<String, Object> row, String key, int fallback) {
        if (row == null) return fallback;
        Object val = row.get(key);
        if (val == null) val = row.get(key.toUpperCase(Locale.ROOT));
        return val instanceof Number n ? n.intValue() : fallback;
    }

    private static String escapeLike(String raw) {
        return raw.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    /** 按 slug 查文章（不限发布状态，仅取必要元数据）：评论删除/隐藏等管理操作用。 */
    public Article getBySlugAnyStatus(String slug) {
        if (slug == null || slug.isBlank()) {
            return null;
        }
        return articleMapper.selectOne(
                new LambdaQueryWrapper<Article>()
                        .select(Article::getId, Article::getSlug, Article::getIsPublished)
                        .eq(Article::getSlug, slug)
        );
    }

    public static int clampPage(int page) {
        return Math.min(Math.max(page, 1), 10_000);
    }

    public static int clampSize(int size, int max) {
        return Math.min(Math.max(size, 1), max);
    }

    /**
     * 获取所有已发布文章的标签（SQL unnest 去重，可按 channel 过滤）
     */
    @Cacheable(value = "articleTags", key = "#channel != null ? #channel.trim().toLowerCase() : 'all'")
    public List<String> getAllTags(String channel) {
        String normalizedChannel = (channel != null && !channel.isBlank() && !"all".equalsIgnoreCase(channel.trim()))
                ? channel.trim().toLowerCase()
                : null;
        List<String> tags = articleMapper.selectDistinctTags(normalizedChannel);
        List<String> result = new ArrayList<>();
        result.add("全部");
        if (tags != null) {
            result.addAll(tags);
        }
        return result;
    }

    /**
     * 管理后台：获取文章列表（含草稿与已发布，不返回大字段正文，附带评论数与排序筛选）
     */
    public Map<String, Object> listAdmin(int page, int size, String status, String channel, String sort, String query) {
        Page<Article> pageParam = new Page<>(clampPage(page), clampSize(size, 100));
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<Article>()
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
                );

        if ("views".equalsIgnoreCase(sort)) {
            wrapper.orderByDesc(Article::getViewCount).orderByDesc(Article::getUpdatedAt);
        } else if ("likes".equalsIgnoreCase(sort)) {
            wrapper.orderByDesc(Article::getLikesCount).orderByDesc(Article::getUpdatedAt);
        } else {
            wrapper.orderByDesc(Article::getIsPinned).orderByDesc(Article::getUpdatedAt);
        }

        if ("PUBLISHED".equalsIgnoreCase(status)) {
            wrapper.eq(Article::getIsPublished, true);
        } else if ("DRAFT".equalsIgnoreCase(status)) {
            wrapper.eq(Article::getIsPublished, false);
        }

        if (channel != null && !channel.isBlank() && !"ALL".equalsIgnoreCase(channel.trim())) {
            wrapper.eq(Article::getChannel, channel.trim().toLowerCase());
        }

        if (query != null && !query.isBlank()) {
            String q = "%" + escapeLike(query.trim()) + "%";
            wrapper.and(w -> w.apply("title ILIKE {0} ESCAPE '\\'", q).or().apply("slug ILIKE {0} ESCAPE '\\'", q));
        }

        IPage<Article> result = articleMapper.selectPage(pageParam, wrapper);
        List<ArticleSummaryDTO> items = result.getRecords().stream()
                .map(ArticleSummaryDTO::from)
                .toList();
        attachCommentCounts(items);

        Map<String, Object> resp = new HashMap<>();
        resp.put("articles", items);
        resp.put("total", result.getTotal());
        resp.put("pages", result.getPages());
        resp.put("current", result.getCurrent());
        return resp;
    }

    /** 批量补齐文章有效评论数（SQL GROUP BY 聚合，排除 HIDDEN）。 */
    public void attachCommentCounts(List<ArticleSummaryDTO> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        List<Long> ids = items.stream().map(ArticleSummaryDTO::getId).filter(Objects::nonNull).toList();
        if (ids.isEmpty()) {
            return;
        }
        List<Map<String, Object>> rows = articleCommentMapper.countByArticleIds(ids);
        Map<Long, Integer> counts = new HashMap<>();
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                Object aidObj = row.get("article_id") != null ? row.get("article_id") : row.get("ARTICLE_ID");
                Object cntObj = row.get("cnt") != null ? row.get("cnt") : row.get("CNT");
                if (aidObj instanceof Number aid && cntObj instanceof Number cnt) {
                    counts.put(aid.longValue(), cnt.intValue());
                }
            }
        }
        for (ArticleSummaryDTO item : items) {
            item.setCommentCount(counts.getOrDefault(item.getId(), 0));
        }
    }

    private void scheduleVectorRebuildAfterCommit(Article article) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    vectorIndexService.rebuildArticleVectorAsync(article);
                }
            });
        } else {
            vectorIndexService.rebuildArticleVectorAsync(article);
        }
    }

    public Article getAdminById(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new IllegalArgumentException("文章不存在");
        }
        return article;
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "articleList", allEntries = true),
            @CacheEvict(value = "articleNav", allEntries = true),
            @CacheEvict(value = "articleDetail", allEntries = true),
            @CacheEvict(value = "articleTags", allEntries = true),
            @CacheEvict(value = "portalOverview", allEntries = true)
    })
    public Article createArticle(ArticleSaveRequest req) {
        Article article = new Article();
        article.setSource("local");
        article.setViewCount(0);
        applySaveFields(article, req, true);
        articleMapper.insert(article);

        scheduleVectorRebuildAfterCommit(article);
        return article;
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "articleList", allEntries = true),
            @CacheEvict(value = "articleNav", allEntries = true),
            @CacheEvict(value = "articleDetail", allEntries = true),
            @CacheEvict(value = "articleTags", allEntries = true),
            @CacheEvict(value = "portalOverview", allEntries = true)
    })
    public Article updateArticle(Long id, ArticleSaveRequest req) {
        Article article = getAdminById(id);
        applySaveFields(article, req, false);
        // 编辑本地 Markdown 后，清除历史 Notion 块 JSON 以便前台统一走 Markdown 渲染
        if (Boolean.TRUE.equals(req.getClearNotionJson()) || "local".equals(article.getSource()) || req.getContent() != null) {
            article.setContentJson(null);
        }
        articleMapper.updateById(article);

        scheduleVectorRebuildAfterCommit(article);
        return article;
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "articleList", allEntries = true),
            @CacheEvict(value = "articleNav", allEntries = true),
            @CacheEvict(value = "articleDetail", allEntries = true),
            @CacheEvict(value = "articleTags", allEntries = true),
            @CacheEvict(value = "portalOverview", allEntries = true)
    })
    public void deleteArticle(Long id) {
        Article existing = getAdminById(id);
        // 文章评论随外键级联删除，先清掉这些评论的点赞记录防孤儿行
        List<Long> commentIds = articleCommentMapper.selectList(
                        new LambdaQueryWrapper<ArticleComment>()
                                .select(ArticleComment::getId)
                                .eq(ArticleComment::getArticleId, id))
                .stream().map(ArticleComment::getId).toList();
        contentLikeService.deleteLikesFor(ContentLikeService.TYPE_ARTICLE_COMMENT, commentIds);
        contentLikeService.deleteLikesFor(ContentLikeService.TYPE_ARTICLE, List.of(id));
        vectorIndexService.deleteArticleVector(existing.getId());
        articleMapper.deleteById(id);
        mediaService.deleteOrphanedArticleImages(
                existing.getId(),
                existing.getCoverImage(),
                existing.getContentMd(),
                existing.getContentJson()
        );
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "articleList", allEntries = true),
            @CacheEvict(value = "articleNav", allEntries = true),
            @CacheEvict(value = "articleDetail", allEntries = true),
            @CacheEvict(value = "articleTags", allEntries = true),
            @CacheEvict(value = "portalOverview", allEntries = true)
    })
    public Article togglePublish(Long id) {
        Article article = getAdminById(id);
        boolean next = !Boolean.TRUE.equals(article.getIsPublished());
        article.setIsPublished(next);
        article.setStatus(next ? "PUBLISHED" : "DRAFT");
        if (next && article.getPublishedAt() == null) {
            article.setPublishedAt(OffsetDateTime.now());
        }
        articleMapper.updateById(article);

        scheduleVectorRebuildAfterCommit(article);
        return article;
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "articleList", allEntries = true),
            @CacheEvict(value = "articleNav", allEntries = true),
            @CacheEvict(value = "articleDetail", allEntries = true),
            @CacheEvict(value = "portalOverview", allEntries = true)
    })
    public Article togglePin(Long id) {
        Article article = getAdminById(id);
        article.setIsPinned(!Boolean.TRUE.equals(article.getIsPinned()));
        articleMapper.updateById(article);
        return article;
    }

    private void applySaveFields(Article article, ArticleSaveRequest req, boolean isNew) {
        String title = req.getTitle().trim();
        article.setTitle(title);

        String requestedSlug = req.getSlug() != null ? req.getSlug().trim() : "";
        String slug = !requestedSlug.isEmpty() ? sanitizeSlug(requestedSlug) : generateSlug(title);
        if (slug.isEmpty() || RESERVED_SLUGS.contains(slug)) {
            slug = "post-" + UUID.randomUUID().toString().substring(0, 8);
        }
        if (slug.length() > MAX_SLUG_LEN - 12) {
            slug = slug.substring(0, MAX_SLUG_LEN - 12).replaceAll("-$", "");
        }
        slug = ensureUniqueSlug(slug, isNew ? null : article.getId());
        article.setSlug(slug);

        String content = req.getContent() != null ? req.getContent() : "";
        article.setContentMd(content);

        String summary = req.getSummary() != null ? req.getSummary().trim() : "";
        if (summary.isEmpty() && !content.isBlank()) {
            summary = extractSummaryFromMarkdown(content);
        }
        article.setSummary(summary);
        article.setCoverImage(req.getCoverImage() != null && !req.getCoverImage().isBlank() ? req.getCoverImage().trim() : null);

        if (req.getChannel() != null && !req.getChannel().isBlank()) {
            String ch = req.getChannel().trim().toLowerCase();
            article.setChannel("algo".equals(ch) ? "algo" : "dev");
        } else if (isNew || article.getChannel() == null || article.getChannel().isBlank()) {
            article.setChannel("dev");
        }

        if (req.getTags() != null) {
            String[] cleanedTags = req.getTags().stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .distinct()
                    .toArray(String[]::new);
            article.setTags(cleanedTags);
        } else if (isNew) {
            article.setTags(new String[0]);
        }

        boolean published = req.getIsPublished() != null
                ? req.getIsPublished()
                : (!isNew && Boolean.TRUE.equals(article.getIsPublished()));
        article.setIsPublished(published);
        article.setStatus(published ? "PUBLISHED" : "DRAFT");
        boolean pinned = req.getIsPinned() != null
                ? req.getIsPinned()
                : (!isNew && Boolean.TRUE.equals(article.getIsPinned()));
        article.setIsPinned(pinned);

        if (published && article.getPublishedAt() == null) {
            article.setPublishedAt(OffsetDateTime.now());
        }

        int words = calculateWordCount(content);
        article.setWordCount(words);
        article.setReadingTime(Math.max(1, (int) Math.ceil(words / 350.0)));
    }

    private String ensureUniqueSlug(String baseSlug, Long currentId) {
        String candidate = baseSlug;
        int suffix = 2;
        while (true) {
            LambdaQueryWrapper<Article> q = new LambdaQueryWrapper<Article>()
                    .select(Article::getId)
                    .eq(Article::getSlug, candidate);
            if (currentId != null) {
                q.ne(Article::getId, currentId);
            }
            Article conflict = articleMapper.selectOne(q);
            if (conflict == null) {
                return candidate;
            }
            candidate = baseSlug + "-" + suffix++;
        }
    }

    private String sanitizeSlug(String raw) {
        return raw.toLowerCase()
                .replaceAll("[^a-z0-9\\u4e00-\\u9fa5-]", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }

    private String generateSlug(String title) {
        return sanitizeSlug(title);
    }

    public static int calculateWordCount(String markdown) {
        if (markdown == null || markdown.isBlank()) {
            return 0;
        }
        String plain = markdown
                .replaceAll("```[\\s\\S]*?```", " ")
                .replaceAll("!\\[[^\\]]*\\]\\([^)]*\\)", " ")
                .replaceAll("\\[([^\\]]*)\\]\\([^)]*\\)", "$1")
                .replaceAll("[#*`>~_|-]", " ")
                .trim();
        if (plain.isEmpty()) {
            return 0;
        }
        // Count CJK characters individually + ASCII word tokens
        int cjkCount = 0;
        StringBuilder nonCjk = new StringBuilder();
        for (int i = 0; i < plain.length(); i++) {
            char c = plain.charAt(i);
            if (c >= '\u4e00' && c <= '\u9fff') {
                cjkCount++;
                nonCjk.append(' ');
            } else {
                nonCjk.append(c);
            }
        }
        String[] words = nonCjk.toString().trim().split("\\s+");
        int asciiWords = (words.length == 1 && words[0].isEmpty()) ? 0 : words.length;
        return cjkCount + asciiWords;
    }

    private String extractSummaryFromMarkdown(String markdown) {
        String plain = markdown
                .replaceAll("```[\\s\\S]*?```", " ")
                .replaceAll("!\\[[^\\]]*\\]\\([^)]*\\)", "")
                .replaceAll("\\[([^\\]]*)\\]\\([^)]*\\)", "$1")
                .replaceAll("(?m)^#{1,6}\\s+", "")
                .replaceAll("[*`>~_]", "")
                .replaceAll("\\s+", " ")
                .trim();
        if (plain.length() <= 140) {
            return plain;
        }
        return plain.substring(0, 140) + "...";
    }
}
