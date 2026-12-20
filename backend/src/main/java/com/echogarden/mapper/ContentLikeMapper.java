package com.echogarden.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.echogarden.entity.ContentLike;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Mapper
public interface ContentLikeMapper extends BaseMapper<ContentLike> {

    @Select("<script>SELECT user_id, COUNT(*) AS cnt FROM content_like "
            + "WHERE user_id IN <foreach collection='userIds' item='uid' open='(' separator=',' close=')'>#{uid}</foreach> "
            + "GROUP BY user_id</script>")
    List<Map<String, Object>> countByUserIds(@Param("userIds") Collection<Long> userIds);

    /**
     * 原子插入点赞记录：并发重复点赞时 ON CONFLICT DO NOTHING 返回 0，
     * 不抛唯一键异常、不会把 PostgreSQL 事务打成 aborted 状态。
     */
    @Insert("INSERT INTO content_like (user_id, target_type, target_id) VALUES (#{userId}, #{targetType}, #{targetId}) "
            + "ON CONFLICT (user_id, target_type, target_id) DO NOTHING")
    int insertIgnore(@Param("userId") Long userId,
                     @Param("targetType") String targetType,
                     @Param("targetId") Long targetId);

    /** 原子删除点赞记录，返回实际删除行数（0 或 1）。 */
    @Delete("DELETE FROM content_like WHERE user_id = #{userId} AND target_type = #{targetType} AND target_id = #{targetId}")
    int deleteByUserTarget(@Param("userId") Long userId,
                           @Param("targetType") String targetType,
                           @Param("targetId") Long targetId);

    /** 目标内容被删除时清理其全部点赞记录，避免孤儿行。 */
    @Delete("<script>DELETE FROM content_like WHERE target_type = #{targetType} AND target_id IN "
            + "<foreach collection='targetIds' item='tid' open='(' separator=',' close=')'>#{tid}</foreach></script>")
    int deleteByTargets(@Param("targetType") String targetType,
                        @Param("targetIds") Collection<Long> targetIds);
}
