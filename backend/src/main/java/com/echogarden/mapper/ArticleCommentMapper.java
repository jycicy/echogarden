package com.echogarden.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.echogarden.entity.ArticleComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Collection;
import java.util.List;

@Mapper
public interface ArticleCommentMapper extends BaseMapper<ArticleComment> {

    @Update("UPDATE article_comment SET likes_count = GREATEST(COALESCE(likes_count, 0) + 1, 0) WHERE id = #{id}")
    int incrementLikes(@Param("id") Long id);

    @Update("UPDATE article_comment SET likes_count = GREATEST(COALESCE(likes_count, 0) - 1, 0) WHERE id = #{id}")
    int decrementLikes(@Param("id") Long id);

    @Select("SELECT COALESCE(likes_count, 0) FROM article_comment WHERE id = #{id}")
    Integer selectLikesCount(@Param("id") Long id);

    /** 每条根评论最多取 limit 条回复（窗口函数），子评论数量有界。 */
    @Select("<script>SELECT * FROM ("
            + "SELECT c.*, ROW_NUMBER() OVER (PARTITION BY c.parent_id ORDER BY c.created_at ASC, c.id ASC) AS rn "
            + "FROM article_comment c "
            + "WHERE c.parent_id IN <foreach collection='parentIds' item='pid' open='(' separator=',' close=')'>#{pid}</foreach> "
            + "AND (c.status IS NULL OR c.status &lt;&gt; 'HIDDEN')"
            + ") ranked WHERE rn &lt;= #{limit} ORDER BY parent_id ASC, created_at ASC, id ASC</script>")
    List<ArticleComment> selectRepliesBounded(@Param("parentIds") Collection<Long> parentIds,
                                              @Param("limit") int limit);
}
