package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echogarden.entity.BlogUser;
import com.echogarden.entity.GuestbookMessage;
import com.echogarden.mapper.GuestbookMessageMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class GuestbookService {

    private static final int MAX_CONTENT_LENGTH = 1000;
    private static final int MAX_REPLIES_PER_ROOT = 100;

    private final GuestbookMessageMapper guestbookMapper;
    private final ContentLikeService contentLikeService;

    public GuestbookService(GuestbookMessageMapper guestbookMapper, ContentLikeService contentLikeService) {
        this.guestbookMapper = guestbookMapper;
        this.contentLikeService = contentLikeService;
    }

    public Map<String, Object> list(int page, int size, Long currentUserId) {
        Page<GuestbookMessage> pageParam = new Page<>(
                ArticleService.clampPage(page), ArticleService.clampSize(size, 50));
        IPage<GuestbookMessage> roots = guestbookMapper.selectPage(
                pageParam,
                new LambdaQueryWrapper<GuestbookMessage>()
                        .isNull(GuestbookMessage::getParentId)
                        .orderByDesc(GuestbookMessage::getCreatedAt)
        );

        List<GuestbookMessage> rootRecords = roots.getRecords();
        List<Long> rootIds = rootRecords.stream().map(GuestbookMessage::getId).toList();
        Map<Long, List<GuestbookMessage>> replyMap = new HashMap<>();

        Set<Long> truncatedRoots = new HashSet<>();
        if (!rootIds.isEmpty()) {
            List<GuestbookMessage> replies = guestbookMapper.selectRepliesBounded(
                    rootIds, MAX_REPLIES_PER_ROOT + 1);
            for (GuestbookMessage reply : replies) {
                List<GuestbookMessage> bucket =
                        replyMap.computeIfAbsent(reply.getParentId(), k -> new ArrayList<>());
                if (bucket.size() < MAX_REPLIES_PER_ROOT) {
                    bucket.add(reply);
                } else {
                    truncatedRoots.add(reply.getParentId());
                }
            }
        }

        List<Long> allIds = new ArrayList<>();
        rootRecords.forEach(msg -> allIds.add(msg.getId()));
        replyMap.values().forEach(list -> list.forEach(msg -> allIds.add(msg.getId())));
        Set<Long> likedIds = contentLikeService.likedIds(
                currentUserId, ContentLikeService.TYPE_GUESTBOOK_MESSAGE, allIds);

        List<Map<String, Object>> items = new ArrayList<>();
        for (GuestbookMessage msg : rootRecords) {
            Map<String, Object> row = toRow(msg, likedIds);
            List<Map<String, Object>> replies = new ArrayList<>();
            for (GuestbookMessage reply : replyMap.getOrDefault(msg.getId(), List.of())) {
                replies.add(toRow(reply, likedIds));
            }
            row.put("replies", replies);
            row.put("repliesTruncated", truncatedRoots.contains(msg.getId()));
            items.add(row);
        }

        Long totalAll = guestbookMapper.selectCount(null);

        Map<String, Object> resp = new HashMap<>();
        resp.put("items", items);
        resp.put("total", roots.getTotal());
        resp.put("totalAll", totalAll != null ? totalAll : 0);
        resp.put("pages", roots.getPages());
        resp.put("current", roots.getCurrent());
        return resp;
    }

    @CacheEvict(value = "portalOverview", allEntries = true)
    public GuestbookMessage create(Long parentId, BlogUser user, String content) {
        if (user == null) {
            throw new IllegalStateException("请先登录后留言");
        }
        String text = content != null ? content.trim() : "";
        if (text.isEmpty()) {
            throw new IllegalArgumentException("留言内容不能为空");
        }
        if (text.length() > MAX_CONTENT_LENGTH) {
            throw new IllegalArgumentException("留言最多 " + MAX_CONTENT_LENGTH + " 个字符");
        }
        if (parentId != null) {
            GuestbookMessage parent = guestbookMapper.selectById(parentId);
            if (parent == null) {
                throw new IllegalArgumentException("所回复的留言不存在");
            }
            // 只支持一层回复：回复子留言时自动挂到根留言下（沿 parent 链上溯，
            // 兼容历史多层数据），否则列表只查根留言的直接回复，这条会不可见。
            Set<Long> seen = new HashSet<>();
            while (parent.getParentId() != null && seen.add(parent.getId())) {
                GuestbookMessage up = guestbookMapper.selectById(parent.getParentId());
                if (up == null) {
                    break;
                }
                parent = up;
            }
            parentId = parent.getId();
        }

        GuestbookMessage msg = new GuestbookMessage();
        msg.setParentId(parentId);
        msg.setUserId(user.getId());
        msg.setAuthorName(user.getDisplayName() != null ? user.getDisplayName() : user.getUsername());
        msg.setAuthorEmail(user.getEmail());
        msg.setAuthorAvatar(user.getAvatarUrl());
        msg.setIsAdmin("ADMIN".equalsIgnoreCase(user.getRole()));
        msg.setContent(text);
        msg.setLikesCount(0);
        guestbookMapper.insert(msg);
        return msg;
    }

    @Transactional
    @CacheEvict(value = "portalOverview", allEntries = true)
    public void delete(Long id, Long currentUserId, boolean isAdmin) {
        GuestbookMessage existing = guestbookMapper.selectById(id);
        if (existing == null) {
            throw new IllegalArgumentException("留言不存在");
        }
        if (!isAdmin && (currentUserId == null || !currentUserId.equals(existing.getUserId()))) {
            throw new IllegalArgumentException("无权删除此留言");
        }
        List<Long> ids = new ArrayList<>();
        List<Long> frontier = List.of(existing.getId());
        while (!frontier.isEmpty()) {
            ids.addAll(frontier);
            frontier = guestbookMapper.selectList(new LambdaQueryWrapper<GuestbookMessage>()
                            .select(GuestbookMessage::getId)
                            .in(GuestbookMessage::getParentId, frontier))
                    .stream().map(GuestbookMessage::getId)
                    .filter(id2 -> !ids.contains(id2)).toList();
        }
        contentLikeService.deleteLikesFor(ContentLikeService.TYPE_GUESTBOOK_MESSAGE, ids);
        guestbookMapper.deleteById(id);
    }

    private Map<String, Object> toRow(GuestbookMessage msg, Set<Long> likedIds) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", msg.getId());
        row.put("parentId", msg.getParentId());
        row.put("userId", msg.getUserId());
        row.put("authorName", msg.getAuthorName());
        row.put("authorAvatar", msg.getAuthorAvatar());
        row.put("isAdmin", Boolean.TRUE.equals(msg.getIsAdmin()));
        row.put("content", msg.getContent());
        row.put("likesCount", msg.getLikesCount() != null ? msg.getLikesCount() : 0);
        row.put("likedByMe", likedIds.contains(msg.getId()));
        row.put("createdAt", msg.getCreatedAt());
        return row;
    }
}
