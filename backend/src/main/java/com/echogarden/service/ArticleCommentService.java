package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echogarden.entity.Article;
import com.echogarden.entity.ArticleComment;
import com.echogarden.entity.BlogUser;
import com.echogarden.mapper.ArticleCommentMapper;
import com.echogarden.mapper.BlogUserMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ArticleCommentService {

    private static final int MAX_CONTENT_LENGTH = 1000;

    private final ArticleCommentMapper commentMapper;
    private final BlogUserMapper userMapper;
    private final ArticleService articleService;
    private final ContentLikeService contentLikeService;

    public ArticleCommentService(ArticleCommentMapper commentMapper,
                                 BlogUserMapper userMapper,
                                 ArticleService articleService,
                                 ContentLikeService contentLikeService) {
        this.commentMapper = commentMapper;
        this.userMapper = userMapper;
        this.articleService = articleService;
        this.contentLikeService = contentLikeService;
    }

    public Map<String, Object> list(String slug, int page, int size, Long currentUserId) {
        Article article = requirePublishedArticle(slug);
        int safeSize = Math.min(Math.max(size, 1), 50);

        IPage<ArticleComment> roots = commentMapper.selectPage(
                new Page<>(Math.max(page, 1), safeSize),
                new LambdaQueryWrapper<ArticleComment>()
                        .eq(ArticleComment::getArticleId, article.getId())
                        .isNull(ArticleComment::getParentId)
                        .ne(ArticleComment::getStatus, "HIDDEN")
                        .orderByAsc(ArticleComment::getCreatedAt)
        );

        List<ArticleComment> rootRecords = roots.getRecords();
        List<Long> rootIds = rootRecords.stream().map(ArticleComment::getId).toList();

        Map<Long, List<ArticleComment>> repliesMap = new HashMap<>();
        if (!rootIds.isEmpty()) {
            List<ArticleComment> replies = commentMapper.selectList(
                    new LambdaQueryWrapper<ArticleComment>()
                            .in(ArticleComment::getParentId, rootIds)
                            .ne(ArticleComment::getStatus, "HIDDEN")
                            .orderByAsc(ArticleComment::getCreatedAt)
            );
            for (ArticleComment reply : replies) {
                repliesMap.computeIfAbsent(reply.getParentId(), k -> new ArrayList<>()).add(reply);
            }
        }

        List<Long> userIds = new ArrayList<>();
        for (ArticleComment c : rootRecords) userIds.add(c.getUserId());
        for (List<ArticleComment> list : repliesMap.values()) {
            for (ArticleComment c : list) userIds.add(c.getUserId());
        }
        Map<Long, BlogUser> users = loadUsers(userIds);

        List<Long> commentIds = new ArrayList<>();
        rootRecords.forEach(c -> commentIds.add(c.getId()));
        repliesMap.values().forEach(list -> list.forEach(c -> commentIds.add(c.getId())));
        Set<Long> likedIds = contentLikeService.likedIds(
                currentUserId, ContentLikeService.TYPE_ARTICLE_COMMENT, commentIds);

        List<Map<String, Object>> items = new ArrayList<>();
        for (ArticleComment root : rootRecords) {
            Map<String, Object> row = toRow(root, users, likedIds);
            List<Map<String, Object>> replies = new ArrayList<>();
            for (ArticleComment reply : repliesMap.getOrDefault(root.getId(), List.of())) {
                replies.add(toRow(reply, users, likedIds));
            }
            row.put("replies", replies);
            items.add(row);
        }

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("items", items);
        resp.put("total", roots.getTotal());
        resp.put("pages", roots.getPages());
        resp.put("current", roots.getCurrent());
        return resp;
    }

    @Transactional
    @CacheEvict(value = "portalOverview", allEntries = true)
    public Map<String, Object> create(String slug, Long userId, Long parentId, String content) {
        Article article = requirePublishedArticle(slug);
        if (userId == null) {
            throw new IllegalStateException("请先登录");
        }
        String text = content != null ? content.trim() : "";
        if (text.isEmpty()) {
            throw new IllegalArgumentException("评论内容不能为空");
        }
        if (text.length() > MAX_CONTENT_LENGTH) {
            throw new IllegalArgumentException("评论最多 " + MAX_CONTENT_LENGTH + " 个字符");
        }
        if (parentId != null) {
            ArticleComment parent = commentMapper.selectById(parentId);
            if (parent == null || !article.getId().equals(parent.getArticleId())) {
                throw new IllegalArgumentException("所回复的评论不存在");
            }
            if (parent.getParentId() != null) {
                // 只支持一层回复，自动挂到根评论下
                parentId = parent.getParentId();
            }
        }

        ArticleComment comment = new ArticleComment();
        comment.setArticleId(article.getId());
        comment.setParentId(parentId);
        comment.setUserId(userId);
        comment.setContent(text);
        comment.setStatus("PUBLISHED");
        comment.setLikesCount(0);
        commentMapper.insert(comment);

        BlogUser user = userMapper.selectById(userId);
        Map<Long, BlogUser> users = user != null ? Map.of(userId, user) : Map.of();
        Map<String, Object> row = toRow(comment, users, Set.of());
        row.put("replies", List.of());
        return row;
    }

    @CacheEvict(value = "portalOverview", allEntries = true)
    public void delete(String slug, Long commentId, Long currentUserId, boolean isAdmin) {
        Article article = requirePublishedArticle(slug);
        ArticleComment existing = commentMapper.selectById(commentId);
        if (existing == null || !article.getId().equals(existing.getArticleId())) {
            throw new IllegalArgumentException("评论不存在");
        }
        if (!isAdmin && (currentUserId == null || !currentUserId.equals(existing.getUserId()))) {
            throw new IllegalArgumentException("无权删除此评论");
        }
        commentMapper.deleteById(commentId);
    }

    private Article requirePublishedArticle(String slug) {
        Article article = articleService.getCachedPublishedArticle(slug);
        if (article == null) {
            throw new IllegalArgumentException("文章不存在或尚未发布");
        }
        return article;
    }

    private Map<Long, BlogUser> loadUsers(List<Long> userIds) {
        List<Long> distinct = userIds.stream().filter(Objects::nonNull).distinct().toList();
        if (distinct.isEmpty()) {
            return Map.of();
        }
        List<BlogUser> rows = userMapper.selectBatchIds(distinct);
        Map<Long, BlogUser> map = new HashMap<>();
        for (BlogUser row : rows) {
            map.put(row.getId(), row);
        }
        return map;
    }

    private Map<String, Object> toRow(ArticleComment c, Map<Long, BlogUser> users, Set<Long> likedIds) {
        BlogUser user = users.get(c.getUserId());
        String authorName = user != null
                ? (user.getDisplayName() != null && !user.getDisplayName().isBlank()
                    ? user.getDisplayName() : user.getUsername())
                : "已注销用户";
        String avatar = user != null && user.getAvatarUrl() != null ? user.getAvatarUrl() : "";

        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", c.getId());
        row.put("parentId", c.getParentId());
        row.put("userId", c.getUserId());
        row.put("authorName", authorName);
        row.put("authorAvatar", avatar);
        row.put("isAdmin", user != null && "ADMIN".equalsIgnoreCase(user.getRole()));
        row.put("content", c.getContent());
        row.put("likesCount", c.getLikesCount() != null ? c.getLikesCount() : 0);
        row.put("likedByMe", likedIds.contains(c.getId()));
        row.put("createdAt", c.getCreatedAt());
        return row;
    }
}
