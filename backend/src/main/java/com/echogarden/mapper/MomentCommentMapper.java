package com.echogarden.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.echogarden.entity.MomentComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Collection;
import java.util.List;

@Mapper
public interface MomentCommentMapper extends BaseMapper<MomentComment> {

    @Update("UPDATE moment_comment SET likes_count = GREATEST(COALESCE(likes_count, 0) + 1, 0) WHERE id = #{id}")
    int incrementLikes(@Param("id") Long id);

    @Update("UPDATE moment_comment SET likes_count = GREATEST(COALESCE(likes_count, 0) - 1, 0) WHERE id = #{id}")
    int decrementLikes(@Param("id") Long id);

    @Select("SELECT COALESCE(likes_count, 0) FROM moment_comment WHERE id = #{id}")
    Integer selectLikesCount(@Param("id") Long id);

    /** 每条动态最多取 limit 条评论（窗口函数），子评论数量有界。 */
    @Select("<script>SELECT * FROM ("
            + "SELECT c.*, ROW_NUMBER() OVER (PARTITION BY c.moment_id ORDER BY c.created_at ASC, c.id ASC) AS rn "
            + "FROM moment_comment c "
            + "WHERE c.moment_id IN <foreach collection='momentIds' item='mid' open='(' separator=',' close=')'>#{mid}</foreach>"
            + ") ranked WHERE rn &lt;= #{limit} ORDER BY moment_id ASC, created_at ASC, id ASC</script>")
    List<MomentComment> selectCommentsBounded(@Param("momentIds") Collection<Long> momentIds,
                                              @Param("limit") int limit);
}
