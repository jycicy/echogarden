package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echogarden.entity.BlogUser;
import com.echogarden.entity.Moment;
import com.echogarden.entity.MomentComment;
import com.echogarden.mapper.MomentCommentMapper;
import com.echogarden.mapper.MomentMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class MomentService {

    private static final int MAX_CONTENT_LENGTH = 1000;
    private static final int MAX_COMMENTS_PER_MOMENT = 100;

    private final MomentMapper momentMapper;
    private final MomentCommentMapper commentMapper;
    private final ContentLikeService contentLikeService;

    public MomentService(MomentMapper momentMapper,
                         MomentCommentMapper commentMapper,
                         ContentLikeService contentLikeService) {
        this.momentMapper = momentMapper;
        this.commentMapper = commentMapper;
        this.contentLikeService = contentLikeService;
    }

    public Map<String, Object> list(int page, int size, Long currentUserId) {
        Page<Moment> pageParam = new Page<>(
                ArticleService.clampPage(page), ArticleService.clampSize(size, 50));
        IPage<Moment> res = momentMapper.selectPage(
                pageParam,
                new LambdaQueryWrapper<Moment>()
                        .orderByDesc(Moment::getIsPinned)
                        .orderByDesc(Moment::getCreatedAt)
        );

        List<Moment> records = res.getRecords();
        List<Long> ids = records.stream().map(Moment::getId).toList();
        Map<Long, List<MomentComment>> commentsMap = new HashMap<>();

        Set<Long> truncatedMoments = new HashSet<>();
        if (!ids.isEmpty()) {
            List<MomentComment> comments = commentMapper.selectCommentsBounded(
                    ids, MAX_COMMENTS_PER_MOMENT + 1);
            for (MomentComment c : comments) {
                List<MomentComment> bucket =
                        commentsMap.computeIfAbsent(c.getMomentId(), k -> new ArrayList<>());
                if (bucket.size() < MAX_COMMENTS_PER_MOMENT) {
                    bucket.add(c);
                } else {
                    truncatedMoments.add(c.getMomentId());
                }
            }
        }

        List<Long> likeTargetIds = new ArrayList<>(ids);
        Set<Long> likedIds = contentLikeService.likedIds(
                currentUserId, ContentLikeService.TYPE_MOMENT, likeTargetIds);

        List<Long> commentIds = new ArrayList<>();
        commentsMap.values().forEach(list -> list.forEach(c -> commentIds.add(c.getId())));
        Set<Long> likedCommentIds = contentLikeService.likedIds(
                currentUserId, ContentLikeService.TYPE_MOMENT_COMMENT, commentIds);

        List<Map<String, Object>> items = new ArrayList<>();
        for (Moment m : records) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", m.getId());
            row.put("authorName", m.getAuthorName());
            row.put("authorAvatar", m.getAuthorAvatar());
            row.put("content", m.getContent());
            row.put("images", m.getImages() != null ? m.getImages() : new String[0]);
            row.put("mood", m.getMood());
            row.put("location", m.getLocation());
            row.put("likesCount", m.getLikesCount() != null ? m.getLikesCount() : 0);
            row.put("likedByMe", likedIds.contains(m.getId()));
            row.put("isPinned", Boolean.TRUE.equals(m.getIsPinned()));
            row.put("createdAt", m.getCreatedAt());

            List<Map<String, Object>> commentRows = new ArrayList<>();
            for (MomentComment c : commentsMap.getOrDefault(m.getId(), List.of())) {
                Map<String, Object> cr = new LinkedHashMap<>();
                cr.put("id", c.getId());
                cr.put("momentId", c.getMomentId());
                cr.put("userId", c.getUserId());
                cr.put("authorName", c.getAuthorName());
                cr.put("authorAvatar", c.getAuthorAvatar());
                cr.put("isAdmin", Boolean.TRUE.equals(c.getIsAdmin()));
                cr.put("content", c.getContent());
                cr.put("likesCount", c.getLikesCount() != null ? c.getLikesCount() : 0);
                cr.put("likedByMe", likedCommentIds.contains(c.getId()));
                cr.put("createdAt", c.getCreatedAt());
                commentRows.add(cr);
            }
            row.put("comments", commentRows);
            row.put("commentsTruncated", truncatedMoments.contains(m.getId()));
            items.add(row);
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("items", items);
        resp.put("total", res.getTotal());
        resp.put("pages", res.getPages());
        resp.put("current", res.getCurrent());
        return resp;
    }

    @CacheEvict(value = "portalOverview", allEntries = true)
    public Moment create(BlogUser author, String content, List<String> images, String mood, String location, Boolean isPinned) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("动态内容不能为空");
        }
        Moment m = new Moment();
        if (author != null) {
            m.setUserId(author.getId());
            m.setAuthorName(author.getDisplayName() != null ? author.getDisplayName() : author.getUsername());
            m.setAuthorAvatar(author.getAvatarUrl() != null && !author.getAvatarUrl().isBlank() ? author.getAvatarUrl() : "/avatar.jpg");
        } else {
            m.setAuthorName("jycicy");
            m.setAuthorAvatar("/avatar.jpg");
        }
        m.setContent(content.trim());
        m.setImages(images != null ? images.stream().filter(s -> s != null && !s.isBlank()).toArray(String[]::new) : new String[0]);
        m.setMood(mood != null && !mood.isBlank() ? mood.trim() : null);
        m.setLocation(location != null && !location.isBlank() ? location.trim() : null);
        m.setLikesCount(0);
        m.setIsPinned(Boolean.TRUE.equals(isPinned));
        momentMapper.insert(m);
        return m;
    }

    @CacheEvict(value = "portalOverview", allEntries = true)
    public MomentComment addComment(Long momentId, BlogUser user, String content) {
        if (user == null) {
            throw new IllegalStateException("请先登录后评论");
        }
        if (momentMapper.selectById(momentId) == null) {
            throw new IllegalArgumentException("动态不存在");
        }
        String text = content != null ? content.trim() : "";
        if (text.isEmpty()) {
            throw new IllegalArgumentException("评论内容不能为空");
        }
        if (text.length() > MAX_CONTENT_LENGTH) {
            throw new IllegalArgumentException("评论最多 " + MAX_CONTENT_LENGTH + " 个字符");
        }

        MomentComment comment = new MomentComment();
        comment.setMomentId(momentId);
        comment.setUserId(user.getId());
        comment.setAuthorName(user.getDisplayName() != null ? user.getDisplayName() : user.getUsername());
        comment.setAuthorAvatar(user.getAvatarUrl());
        comment.setIsAdmin("ADMIN".equalsIgnoreCase(user.getRole()));
        comment.setContent(text);
        comment.setLikesCount(0);
        commentMapper.insert(comment);
        return comment;
    }

    @Transactional
    @CacheEvict(value = "portalOverview", allEntries = true)
    public void deleteMoment(Long id) {
        // 评论随外键级联删除；先清动态本身与全部评论的点赞记录防孤儿行
        List<Long> commentIds = commentMapper.selectList(
                        new LambdaQueryWrapper<MomentComment>()
                                .select(MomentComment::getId)
                                .eq(MomentComment::getMomentId, id))
                .stream().map(MomentComment::getId).toList();
        contentLikeService.deleteLikesFor(ContentLikeService.TYPE_MOMENT_COMMENT, commentIds);
        contentLikeService.deleteLikesFor(ContentLikeService.TYPE_MOMENT, List.of(id));
        momentMapper.deleteById(id);
    }

    @Transactional
    @CacheEvict(value = "portalOverview", allEntries = true)
    public void deleteComment(Long commentId, Long currentUserId, boolean isAdmin) {
        MomentComment existing = commentMapper.selectById(commentId);
        if (existing == null) {
            throw new IllegalArgumentException("评论不存在");
        }
        if (!isAdmin && (currentUserId == null || !currentUserId.equals(existing.getUserId()))) {
            throw new IllegalArgumentException("无权删除此评论");
        }
        contentLikeService.deleteLikesFor(
                ContentLikeService.TYPE_MOMENT_COMMENT, List.of(commentId));
        commentMapper.deleteById(commentId);
    }
}
