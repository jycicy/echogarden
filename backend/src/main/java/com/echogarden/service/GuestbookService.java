package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echogarden.entity.BlogUser;
import com.echogarden.entity.GuestbookMessage;
import com.echogarden.mapper.GuestbookMessageMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class GuestbookService {

    private final GuestbookMessageMapper guestbookMapper;

    public GuestbookService(GuestbookMessageMapper guestbookMapper) {
        this.guestbookMapper = guestbookMapper;
    }

    public Map<String, Object> list(int page, int size) {
        Page<GuestbookMessage> pageParam = new Page<>(page, size);
        IPage<GuestbookMessage> roots = guestbookMapper.selectPage(
                pageParam,
                new LambdaQueryWrapper<GuestbookMessage>()
                        .isNull(GuestbookMessage::getParentId)
                        .orderByDesc(GuestbookMessage::getCreatedAt)
        );

        List<GuestbookMessage> rootRecords = roots.getRecords();
        List<Long> rootIds = rootRecords.stream().map(GuestbookMessage::getId).toList();
        Map<Long, List<GuestbookMessage>> replyMap = new HashMap<>();

        if (!rootIds.isEmpty()) {
            List<GuestbookMessage> replies = guestbookMapper.selectList(
                    new LambdaQueryWrapper<GuestbookMessage>()
                            .in(GuestbookMessage::getParentId, rootIds)
                            .orderByAsc(GuestbookMessage::getCreatedAt)
            );
            for (GuestbookMessage reply : replies) {
                replyMap.computeIfAbsent(reply.getParentId(), k -> new ArrayList<>()).add(reply);
            }
        }

        List<Map<String, Object>> items = new ArrayList<>();
        for (GuestbookMessage msg : rootRecords) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", msg.getId());
            row.put("userId", msg.getUserId());
            row.put("authorName", msg.getAuthorName());
            row.put("authorAvatar", msg.getAuthorAvatar());
            row.put("isAdmin", Boolean.TRUE.equals(msg.getIsAdmin()));
            row.put("content", msg.getContent());
            row.put("likesCount", msg.getLikesCount() != null ? msg.getLikesCount() : 0);
            row.put("createdAt", msg.getCreatedAt());
            row.put("replies", replyMap.getOrDefault(msg.getId(), List.of()));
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
    public GuestbookMessage create(Long parentId, BlogUser user, String guestName, String guestEmail, String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("留言内容不能为空");
        }
        if (parentId != null && guestbookMapper.selectById(parentId) == null) {
            throw new IllegalArgumentException("所回复的留言不存在");
        }

        GuestbookMessage msg = new GuestbookMessage();
        msg.setParentId(parentId);
        if (user != null) {
            msg.setUserId(user.getId());
            msg.setAuthorName(user.getDisplayName() != null ? user.getDisplayName() : user.getUsername());
            msg.setAuthorEmail(user.getEmail());
            msg.setAuthorAvatar(user.getAvatarUrl());
            msg.setIsAdmin("ADMIN".equalsIgnoreCase(user.getRole()));
        } else {
            String name = guestName != null && !guestName.isBlank() ? guestName.trim() : "匿名访客";
            msg.setAuthorName(name);
            msg.setAuthorEmail(guestEmail != null && !guestEmail.isBlank() ? guestEmail.trim() : null);
            msg.setIsAdmin(false);
        }
        msg.setContent(content.trim());
        msg.setLikesCount(0);
        guestbookMapper.insert(msg);
        return msg;
    }

    public int like(Long id) {
        guestbookMapper.incrementLikes(id);
        GuestbookMessage updated = guestbookMapper.selectById(id);
        return updated != null && updated.getLikesCount() != null ? updated.getLikesCount() : 0;
    }

    @CacheEvict(value = "portalOverview", allEntries = true)
    public void delete(Long id, Long currentUserId, boolean isAdmin) {
        GuestbookMessage existing = guestbookMapper.selectById(id);
        if (existing == null) {
            throw new IllegalArgumentException("留言不存在");
        }
        if (!isAdmin && (currentUserId == null || !currentUserId.equals(existing.getUserId()))) {
            throw new IllegalArgumentException("无权删除此留言");
        }
        guestbookMapper.deleteById(id);
    }
}
