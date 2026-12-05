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

import java.util.*;

@Service
public class MomentService {

    private final MomentMapper momentMapper;
    private final MomentCommentMapper commentMapper;

    public MomentService(MomentMapper momentMapper, MomentCommentMapper commentMapper) {
        this.momentMapper = momentMapper;
        this.commentMapper = commentMapper;
    }

    public Map<String, Object> list(int page, int size) {
        Page<Moment> pageParam = new Page<>(page, size);
        IPage<Moment> res = momentMapper.selectPage(
                pageParam,
                new LambdaQueryWrapper<Moment>()
                        .orderByDesc(Moment::getIsPinned)
                        .orderByDesc(Moment::getCreatedAt)
        );

        List<Moment> records = res.getRecords();
        List<Long> ids = records.stream().map(Moment::getId).toList();
        Map<Long, List<MomentComment>> commentsMap = new HashMap<>();

        if (!ids.isEmpty()) {
            List<MomentComment> comments = commentMapper.selectList(
                    new LambdaQueryWrapper<MomentComment>()
                            .in(MomentComment::getMomentId, ids)
                            .orderByAsc(MomentComment::getCreatedAt)
            );
            for (MomentComment c : comments) {
                commentsMap.computeIfAbsent(c.getMomentId(), k -> new ArrayList<>()).add(c);
            }
        }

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
            row.put("isPinned", Boolean.TRUE.equals(m.getIsPinned()));
            row.put("createdAt", m.getCreatedAt());
            row.put("comments", commentsMap.getOrDefault(m.getId(), List.of()));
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

    public int like(Long id) {
        momentMapper.incrementLikes(id);
        Moment updated = momentMapper.selectById(id);
        return updated != null && updated.getLikesCount() != null ? updated.getLikesCount() : 0;
    }

    public MomentComment addComment(Long momentId, BlogUser user, String guestName, String content) {
        if (momentMapper.selectById(momentId) == null) {
            throw new IllegalArgumentException("动态不存在");
        }
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("评论内容不能为空");
        }

        MomentComment comment = new MomentComment();
        comment.setMomentId(momentId);
        if (user != null) {
            comment.setUserId(user.getId());
            comment.setAuthorName(user.getDisplayName() != null ? user.getDisplayName() : user.getUsername());
            comment.setAuthorAvatar(user.getAvatarUrl());
            comment.setIsAdmin("ADMIN".equalsIgnoreCase(user.getRole()));
        } else {
            String name = guestName != null && !guestName.isBlank() ? guestName.trim() : "路过的旅人";
            comment.setAuthorName(name);
            comment.setIsAdmin(false);
        }
        comment.setContent(content.trim());
        commentMapper.insert(comment);
        return comment;
    }

    @CacheEvict(value = "portalOverview", allEntries = true)
    public void deleteMoment(Long id) {
        momentMapper.deleteById(id);
    }

    public void deleteComment(Long commentId) {
        commentMapper.deleteById(commentId);
    }
}
