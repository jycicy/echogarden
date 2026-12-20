package com.echogarden.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.echogarden.entity.GuestbookMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Mapper
public interface GuestbookMessageMapper extends BaseMapper<GuestbookMessage> {

    @Select("<script>SELECT user_id, COUNT(*) AS cnt FROM guestbook_message "
            + "WHERE user_id IN <foreach collection='userIds' item='uid' open='(' separator=',' close=')'>#{uid}</foreach> "
            + "GROUP BY user_id</script>")
    List<Map<String, Object>> countByUserIds(@Param("userIds") Collection<Long> userIds);

    @Select("SELECT COUNT(*) FROM guestbook_message WHERE user_id = #{userId} AND created_at >= #{since}")
    long countUserMessagesSince(@Param("userId") Long userId, @Param("since") OffsetDateTime since);

    @Select("SELECT pg_advisory_xact_lock(710010000000000 + #{userId})")
    String lockUserQuota(@Param("userId") Long userId);

    @Update("UPDATE guestbook_message SET likes_count = GREATEST(COALESCE(likes_count, 0) + 1, 0) WHERE id = #{id}")
    int incrementLikes(@Param("id") Long id);

    @Update("UPDATE guestbook_message SET likes_count = GREATEST(COALESCE(likes_count, 0) - 1, 0) WHERE id = #{id}")
    int decrementLikes(@Param("id") Long id);

    @Select("SELECT COALESCE(likes_count, 0) FROM guestbook_message WHERE id = #{id}")
    Integer selectLikesCount(@Param("id") Long id);

    /** 每条根留言最多取 limit 条回复（窗口函数），子留言数量有界。 */
    @Select("<script>SELECT * FROM ("
            + "SELECT m.*, ROW_NUMBER() OVER (PARTITION BY m.parent_id ORDER BY m.created_at ASC, m.id ASC) AS rn "
            + "FROM guestbook_message m "
            + "WHERE m.parent_id IN <foreach collection='parentIds' item='pid' open='(' separator=',' close=')'>#{pid}</foreach>"
            + ") ranked WHERE rn &lt;= #{limit} ORDER BY parent_id ASC, created_at ASC, id ASC</script>")
    List<GuestbookMessage> selectRepliesBounded(@Param("parentIds") Collection<Long> parentIds,
                                                @Param("limit") int limit);
}
