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
    /** 每条根评论最多返回的回复数（多取 1 条判断是否截断）。 */
    private static final int MAX_REPLIES_PER_ROOT = 100;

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
                new Page<>(ArticleService.clampPage(page), safeSize),
                new LambdaQueryWrapper<ArticleComment>()
                        .eq(ArticleComment::getArticleId, article.getId())
                        .isNull(ArticleComment::getParentId)
                        .and(w -> w.isNull(ArticleComment::getStatus)
                                .or().ne(ArticleComment::getStatus, "HIDDEN"))
                        .orderByAsc(ArticleComment::getCreatedAt)
        );

        List<ArticleComment> rootRecords = roots.getRecords();
        List<Long> rootIds = rootRecords.stream().map(ArticleComment::getId).toList();

        Map<Long, List<ArticleComment>> repliesMap = new HashMap<>();
        Set<Long> truncatedRoots = new HashSet<>();
        if (!rootIds.isEmpty()) {
            // 窗口函数限每根最多 MAX+1 条，子评论再多也不会一次全拉出来
            List<ArticleComment> replies = commentMapper.selectRepliesBounded(
                    rootIds, MAX_REPLIES_PER_ROOT + 1);
            for (ArticleComment reply : replies) {
                List<ArticleComment> bucket =
                        repliesMap.computeIfAbsent(reply.getParentId(), k -> new ArrayList<>());
                if (bucket.size() < MAX_REPLIES_PER_ROOT) {
                    bucket.add(reply);
                } else {
                    truncatedRoots.add(reply.getParentId());
                }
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
            row.put("repliesTruncated", truncatedRoots.contains(root.getId()));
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
            if (isHidden(parent)) {
                throw new IllegalArgumentException("所回复的评论不存在");
            }
            if (parent.getParentId() != null) {
                // 只支持一层回复，自动挂到根评论下
                ArticleComment root = commentMapper.selectById(parent.getParentId());
                if (root == null || isHidden(root)) {
                    throw new IllegalArgumentException("所回复的评论不存在");
                }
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

    /**
     * 删除评论：本人或管理员。文章取消发布后仍可删（管理/清理场景），
     * 所以这里只校验 slug 对应文章存在、评论属于该文章，不要求已发布。
     * 同时清理该评论及其回复的点赞记录。
     */
    @Transactional
    @CacheEvict(value = "portalOverview", allEntries = true)
    public void delete(String slug, Long commentId, Long currentUserId, boolean isAdmin) {
        ArticleComment existing = requireCommentOfArticle(slug, commentId);
        if (!isAdmin && (currentUserId == null || !currentUserId.equals(existing.getUserId()))) {
            throw new IllegalArgumentException("无权删除此评论");
        }
        List<Long> ids = new ArrayList<>();
        List<Long> frontier = List.of(existing.getId());
        while (!frontier.isEmpty()) {
            ids.addAll(frontier);
            frontier = commentMapper.selectList(new LambdaQueryWrapper<ArticleComment>()
                            .select(ArticleComment::getId)
                            .in(ArticleComment::getParentId, frontier))
                    .stream().map(ArticleComment::getId)
                    .filter(id2 -> !ids.contains(id2)).toList();
        }
        contentLikeService.deleteLikesFor(ContentLikeService.TYPE_ARTICLE_COMMENT, ids);
        commentMapper.deleteById(commentId);
    }

    /**
     * 文章评论点赞：必须校验 slug 是已发布文章、评论属于该文章且未被隐藏
     * （含其根评论未被隐藏），不能拿别的文章/草稿的评论 id 直接刷赞。
     */
    public Map<String, Object> like(String slug, Long commentId, Long userId) {
        Article article = requirePublishedArticle(slug);
        ArticleComment comment = commentMapper.selectById(commentId);
        if (comment == null || !article.getId().equals(comment.getArticleId()) || isHidden(comment)) {
            throw new IllegalArgumentException("评论不存在");
        }
        if (comment.getParentId() != null) {
            ArticleComment root = commentMapper.selectById(comment.getParentId());
            if (root == null || isHidden(root)) {
                throw new IllegalArgumentException("评论不存在");
            }
        }
        return contentLikeService.toggle(userId, ContentLikeService.TYPE_ARTICLE_COMMENT, commentId);
    }

    /** 管理员隐藏 / 恢复评论（事后处理垃圾评论；文章取消发布后也可操作）。 */
    @Transactional
    @CacheEvict(value = "portalOverview", allEntries = true)
    public Map<String, Object> setHidden(String slug, Long commentId, boolean isAdmin, boolean hidden) {
        if (!isAdmin) {
            throw new IllegalArgumentException("无权操作此评论");
        }
        ArticleComment existing = requireCommentOfArticle(slug, commentId);
        existing.setStatus(hidden ? "HIDDEN" : "PUBLISHED");
        commentMapper.updateById(existing);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("id", existing.getId());
        res.put("status", existing.getStatus());
        return res;
    }

    private ArticleComment requireCommentOfArticle(String slug, Long commentId) {
        Article article = articleService.getBySlugAnyStatus(slug);
        ArticleComment existing = commentId != null ? commentMapper.selectById(commentId) : null;
        if (article == null || existing == null || !article.getId().equals(existing.getArticleId())) {
            throw new IllegalArgumentException("评论不存在");
        }
        return existing;
    }

    private boolean isHidden(ArticleComment comment) {
        return "HIDDEN".equalsIgnoreCase(comment.getStatus());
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
