package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.echogarden.entity.ContentLike;
import com.echogarden.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 统一点赞服务：登录用户对内容点赞 / 取消点赞，记录表 + 计数同步更新。
 */
@Service
public class ContentLikeService {

    public static final String TYPE_ARTICLE = "ARTICLE";
    public static final String TYPE_ARTICLE_COMMENT = "ARTICLE_COMMENT";
    public static final String TYPE_MOMENT = "MOMENT";
    public static final String TYPE_MOMENT_COMMENT = "MOMENT_COMMENT";
    public static final String TYPE_GUESTBOOK_MESSAGE = "GUESTBOOK_MESSAGE";

    private final ContentLikeMapper likeMapper;
    private final ArticleMapper articleMapper;
    private final ArticleCommentMapper articleCommentMapper;
    private final MomentMapper momentMapper;
    private final MomentCommentMapper momentCommentMapper;
    private final GuestbookMessageMapper guestbookMapper;

    public ContentLikeService(
            ContentLikeMapper likeMapper,
            ArticleMapper articleMapper,
            ArticleCommentMapper articleCommentMapper,
            MomentMapper momentMapper,
            MomentCommentMapper momentCommentMapper,
            GuestbookMessageMapper guestbookMapper) {
        this.likeMapper = likeMapper;
        this.articleMapper = articleMapper;
        this.articleCommentMapper = articleCommentMapper;
        this.momentMapper = momentMapper;
        this.momentCommentMapper = momentCommentMapper;
        this.guestbookMapper = guestbookMapper;
    }

    /**
     * 点赞 toggle，全程原子操作、不靠异常控制流程：
     * 先原子 DELETE（影响行数 1 = 取消点赞），删不到再
     * INSERT ... ON CONFLICT DO NOTHING（影响行数 1 = 新增点赞，
     * 0 = 并发下别人已插入、视作已点赞且不重复计数）。
     * 避免唯一键异常把 PostgreSQL 事务打成 aborted 后后续查询全部失败。
     */
    @Transactional
    public Map<String, Object> toggle(Long userId, String targetType, Long targetId) {
        if (userId == null) {
            throw new IllegalStateException("请先登录");
        }
        String type = normalizeType(targetType);
        ensureTargetExists(type, targetId);

        int removed = likeMapper.deleteByUserTarget(userId, type, targetId);
        boolean liked;
        if (removed > 0) {
            changeCount(type, targetId, -1);
            liked = false;
        } else {
            int inserted = likeMapper.insertIgnore(userId, type, targetId);
            if (inserted > 0) {
                changeCount(type, targetId, 1);
            }
            liked = true;
        }
        return result(liked, currentCount(type, targetId));
    }

    /** 目标内容删除时清理其点赞记录（调用方负责在同一事务内调用）。 */
    public void deleteLikesFor(String targetType, Collection<Long> targetIds) {
        if (targetIds == null || targetIds.isEmpty()) {
            return;
        }
        List<Long> ids = targetIds.stream().filter(Objects::nonNull).distinct().toList();
        if (!ids.isEmpty()) {
            likeMapper.deleteByTargets(normalizeType(targetType), ids);
        }
    }

    /** 当前用户已点赞的 targetId 集合，游客返回空集合。 */
    public Set<Long> likedIds(Long userId, String targetType, Collection<Long> targetIds) {
        if (userId == null || targetIds == null || targetIds.isEmpty()) {
            return Set.of();
        }
        List<ContentLike> rows = likeMapper.selectList(new LambdaQueryWrapper<ContentLike>()
                .eq(ContentLike::getUserId, userId)
                .eq(ContentLike::getTargetType, normalizeType(targetType))
                .in(ContentLike::getTargetId, targetIds));
        Set<Long> ids = new HashSet<>();
        for (ContentLike row : rows) {
            ids.add(row.getTargetId());
        }
        return ids;
    }

    public int count(String targetType, Long targetId) {
        Long total = likeMapper.selectCount(new LambdaQueryWrapper<ContentLike>()
                .eq(ContentLike::getTargetType, normalizeType(targetType))
                .eq(ContentLike::getTargetId, targetId));
        return total != null ? total.intValue() : 0;
    }

    private Map<String, Object> result(boolean liked, int likesCount) {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("liked", liked);
        res.put("likesCount", likesCount);
        return res;
    }

    private String normalizeType(String targetType) {
        if (targetType == null) {
            throw new IllegalArgumentException("未知的点赞对象");
        }
        String type = targetType.trim().toUpperCase();
        switch (type) {
            case TYPE_ARTICLE:
            case TYPE_ARTICLE_COMMENT:
            case TYPE_MOMENT:
            case TYPE_MOMENT_COMMENT:
            case TYPE_GUESTBOOK_MESSAGE:
                return type;
            default:
                throw new IllegalArgumentException("未知的点赞对象");
        }
    }

    private void ensureTargetExists(String type, Long id) {
        if (id == null) {
            throw new IllegalArgumentException("点赞对象不存在");
        }
        boolean exists;
        switch (type) {
            case TYPE_ARTICLE:
                exists = articleMapper.selectById(id) != null;
                break;
            case TYPE_ARTICLE_COMMENT:
                exists = articleCommentMapper.selectById(id) != null;
                break;
            case TYPE_MOMENT:
                exists = momentMapper.selectById(id) != null;
                break;
            case TYPE_MOMENT_COMMENT:
                exists = momentCommentMapper.selectById(id) != null;
                break;
            case TYPE_GUESTBOOK_MESSAGE:
                exists = guestbookMapper.selectById(id) != null;
                break;
            default:
                exists = false;
        }
        if (!exists) {
            throw new IllegalArgumentException("点赞对象不存在");
        }
    }

    private void changeCount(String type, Long id, int delta) {
        switch (type) {
            case TYPE_ARTICLE:
                if (delta > 0) articleMapper.incrementLikes(id);
                else articleMapper.decrementLikes(id);
                break;
            case TYPE_ARTICLE_COMMENT:
                if (delta > 0) articleCommentMapper.incrementLikes(id);
                else articleCommentMapper.decrementLikes(id);
                break;
            case TYPE_MOMENT:
                if (delta > 0) momentMapper.incrementLikes(id);
                else momentMapper.decrementLikes(id);
                break;
            case TYPE_MOMENT_COMMENT:
                if (delta > 0) momentCommentMapper.incrementLikes(id);
                else momentCommentMapper.decrementLikes(id);
                break;
            case TYPE_GUESTBOOK_MESSAGE:
                if (delta > 0) guestbookMapper.incrementLikes(id);
                else guestbookMapper.decrementLikes(id);
                break;
            default:
                break;
        }
    }

    /** 直接查计数列，避免拿到 MyBatis 一级缓存里的旧实体值。 */
    private int currentCount(String type, Long id) {
        Integer count = switch (type) {
            case TYPE_ARTICLE -> articleMapper.selectLikesCount(id);
            case TYPE_ARTICLE_COMMENT -> articleCommentMapper.selectLikesCount(id);
            case TYPE_MOMENT -> momentMapper.selectLikesCount(id);
            case TYPE_MOMENT_COMMENT -> momentCommentMapper.selectLikesCount(id);
            case TYPE_GUESTBOOK_MESSAGE -> guestbookMapper.selectLikesCount(id);
            default -> 0;
        };
        return count != null ? count : 0;
    }
}
