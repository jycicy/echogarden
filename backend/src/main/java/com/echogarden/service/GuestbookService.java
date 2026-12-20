package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echogarden.entity.BlogUser;
import com.echogarden.entity.GuestbookMessage;
import com.echogarden.exception.GuestbookQuotaExceededException;
import com.echogarden.mapper.GuestbookMessageMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
public class GuestbookService {

    public static final int WEEKLY_USER_LIMIT = 7;
    public static final Set<String> ALLOWED_MOODS = Set.of("visit", "spark", "coffee", "idea", "night");
    private static final ZoneId QUOTA_ZONE = ZoneId.of("Asia/Shanghai");
    private static final int MAX_CONTENT_LENGTH = 1000;
    private static final int MAX_REPLIES_PER_ROOT = 100;

    private final GuestbookMessageMapper guestbookMapper;
    private final ContentLikeService contentLikeService;

    public GuestbookService(GuestbookMessageMapper guestbookMapper, ContentLikeService contentLikeService) {
        this.guestbookMapper = guestbookMapper;
        this.contentLikeService = contentLikeService;
    }

    public Map<String, Object> list(int page, int size, Long currentUserId) {
        return list(page, size, currentUserId, false, "latest", null);
    }

    public Map<String, Object> list(int page, int size, Long currentUserId, boolean isAdmin) {
        return list(page, size, currentUserId, isAdmin, "latest", null);
    }

    public Map<String, Object> list(int page, int size, Long currentUserId, boolean isAdmin, String sort, String filter) {
        Page<GuestbookMessage> pageParam = new Page<>(
                ArticleService.clampPage(page), ArticleService.clampSize(size, 50));

        LambdaQueryWrapper<GuestbookMessage> query = new LambdaQueryWrapper<GuestbookMessage>()
                .isNull(GuestbookMessage::getParentId);

        if (filter != null && !filter.isBlank()) {
            String normalizedFilter = filter.trim().toLowerCase(Locale.ROOT);
            if ("gardener".equals(normalizedFilter)) {
                query.and(w -> w
                        .eq(GuestbookMessage::getIsAdmin, true)
                        .or()
                        .eq(GuestbookMessage::getIsPinned, true)
                        .or()
                        .apply("EXISTS (SELECT 1 FROM guestbook_message r WHERE r.parent_id = guestbook_message.id AND r.is_admin = TRUE)")
                );
            } else if (ALLOWED_MOODS.contains(normalizedFilter)) {
                query.eq(GuestbookMessage::getMood, normalizedFilter);
            }
        }

        query.orderByDesc(GuestbookMessage::getIsPinned);
        if ("popular".equalsIgnoreCase(sort)) {
            query.orderByDesc(GuestbookMessage::getLikesCount)
                 .orderByDesc(GuestbookMessage::getCreatedAt);
        } else {
            query.orderByDesc(GuestbookMessage::getCreatedAt);
        }

        IPage<GuestbookMessage> roots = guestbookMapper.selectPage(pageParam, query);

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
        resp.put("quota", buildQuota(currentUserId, isAdmin));
        return resp;
    }

    @Transactional
    @CacheEvict(value = "portalOverview", allEntries = true)
    public GuestbookMessage create(Long parentId, BlogUser user, String content) {
        return create(parentId, user, content, null);
    }

    @Transactional
    @CacheEvict(value = "portalOverview", allEntries = true)
    public GuestbookMessage create(Long parentId, BlogUser user, String content, String mood) {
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

        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());
        if (!isAdmin) {
            guestbookMapper.lockUserQuota(user.getId());
            long used = guestbookMapper.countUserMessagesSince(user.getId(), currentWeekStart());
            if (used >= WEEKLY_USER_LIMIT) {
                throw new GuestbookQuotaExceededException(
                        "本周留言次数已达上限（每周限 " + WEEKLY_USER_LIMIT + " 次），下周一 00:00 自动重置");
            }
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

        String normalizedMood = null;
        if (parentId == null && mood != null && !mood.isBlank()) {
            String candidate = mood.trim().toLowerCase(Locale.ROOT);
            if (ALLOWED_MOODS.contains(candidate)) {
                normalizedMood = candidate;
            }
        }

        GuestbookMessage msg = new GuestbookMessage();
        msg.setParentId(parentId);
        msg.setUserId(user.getId());
        msg.setAuthorName(user.getDisplayName() != null ? user.getDisplayName() : user.getUsername());
        msg.setAuthorEmail(user.getEmail());
        msg.setAuthorAvatar(user.getAvatarUrl());
        msg.setIsAdmin("ADMIN".equalsIgnoreCase(user.getRole()));
        msg.setContent(text);
        msg.setMood(normalizedMood);
        msg.setIsPinned(false);
        msg.setLikesCount(0);
        guestbookMapper.insert(msg);
        return msg;
    }

    @Transactional
    @CacheEvict(value = "portalOverview", allEntries = true)
    public Map<String, Object> togglePin(Long id) {
        GuestbookMessage existing = guestbookMapper.selectById(id);
        if (existing == null) {
            throw new IllegalArgumentException("留言不存在");
        }
        if (existing.getParentId() != null) {
            throw new IllegalArgumentException("仅支持置顶主留言");
        }
        boolean nextPinned = !Boolean.TRUE.equals(existing.getIsPinned());
        existing.setIsPinned(nextPinned);
        guestbookMapper.updateById(existing);
        return Map.of("id", id, "isPinned", nextPinned);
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
        row.put("mood", msg.getMood());
        row.put("isPinned", Boolean.TRUE.equals(msg.getIsPinned()));
        row.put("likesCount", msg.getLikesCount() != null ? msg.getLikesCount() : 0);
        row.put("likedByMe", likedIds.contains(msg.getId()));
        row.put("createdAt", msg.getCreatedAt());
        return row;
    }

    private OffsetDateTime currentWeekStart() {
        ZonedDateTime now = ZonedDateTime.now(QUOTA_ZONE);
        return now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .toLocalDate()
                .atStartOfDay(QUOTA_ZONE)
                .toOffsetDateTime();
    }

    private Map<String, Object> buildQuota(Long userId, boolean isAdmin) {
        OffsetDateTime weekStart = currentWeekStart();
        long used = userId != null ? guestbookMapper.countUserMessagesSince(userId, weekStart) : 0L;
        Map<String, Object> quota = new LinkedHashMap<>();
        quota.put("unlimited", isAdmin);
        quota.put("limit", WEEKLY_USER_LIMIT);
        quota.put("used", used);
        quota.put("remaining", isAdmin ? null : Math.max(0L, WEEKLY_USER_LIMIT - used));
        quota.put("resetAt", weekStart.plusWeeks(1));
        return quota;
    }
}
