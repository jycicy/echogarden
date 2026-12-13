package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.echogarden.entity.ContentLike;
import com.echogarden.entity.MomentComment;
import com.echogarden.mapper.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 统一点赞服务：登录用户对内容点赞 / 取消点赞，记录表 + 计数同步更新。
 */
@Service
public class ContentLikeService {

    public static final String TYPE_ARTICLE_COMMENT = "ARTICLE_COMMENT";
    public static final String TYPE_MOMENT = "MOMENT";
    public static final String TYPE_MOMENT_COMMENT = "MOMENT_COMMENT";
    public static final String TYPE_GUESTBOOK_MESSAGE = "GUESTBOOK_MESSAGE";

    private final ContentLikeMapper likeMapper;
    private final ArticleCommentMapper articleCommentMapper;
    private final MomentMapper momentMapper;
    private final MomentCommentMapper momentCommentMapper;
    private final GuestbookMessageMapper guestbookMapper;

    public ContentLikeService(
            ContentLikeMapper likeMapper,
            ArticleCommentMapper articleCommentMapper,
            MomentMapper momentMapper,
            MomentCommentMapper momentCommentMapper,
            GuestbookMessageMapper guestbookMapper) {
        this.likeMapper = likeMapper;
        this.articleCommentMapper = articleCommentMapper;
        this.momentMapper = momentMapper;
        this.momentCommentMapper = momentCommentMapper;
        this.guestbookMapper = guestbookMapper;
    }

    @Transactional
    public Map<String, Object> toggle(Long userId, String targetType, Long targetId) {
        if (userId == null) {
            throw new IllegalStateException("请先登录");
        }
        String type = normalizeType(targetType);
        ensureTargetExists(type, targetId);

        int removed = likeMapper.delete(new LambdaQueryWrapper<ContentLike>()
                .eq(ContentLike::getUserId, userId)
                .eq(ContentLike::getTargetType, type)
                .eq(ContentLike::getTargetId, targetId));

        boolean liked;
        if (removed > 0) {
            changeCount(type, targetId, -1);
            liked = false;
        } else {
            ContentLike like = new ContentLike();
            like.setUserId(userId);
            like.setTargetType(type);
            like.setTargetId(targetId);
            try {
                likeMapper.insert(like);
                changeCount(type, targetId, 1);
            } catch (DuplicateKeyException e) {
                // 并发重复点赞：记录已存在，视作已点赞，不重复累加
                liked = true;
                return result(liked, currentCount(type, targetId));
            }
            liked = true;
        }
        return result(liked, currentCount(type, targetId));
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

    private int currentCount(String type, Long id) {
        switch (type) {
            case TYPE_ARTICLE_COMMENT: {
                var row = articleCommentMapper.selectById(id);
                return row != null && row.getLikesCount() != null ? row.getLikesCount() : 0;
            }
            case TYPE_MOMENT: {
                var row = momentMapper.selectById(id);
                return row != null && row.getLikesCount() != null ? row.getLikesCount() : 0;
            }
            case TYPE_MOMENT_COMMENT: {
                MomentComment row = momentCommentMapper.selectById(id);
                return row != null && row.getLikesCount() != null ? row.getLikesCount() : 0;
            }
            case TYPE_GUESTBOOK_MESSAGE: {
                var row = guestbookMapper.selectById(id);
                return row != null && row.getLikesCount() != null ? row.getLikesCount() : 0;
            }
            default:
                return 0;
        }
    }
}
