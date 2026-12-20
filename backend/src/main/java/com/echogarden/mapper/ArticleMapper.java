package com.echogarden.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.echogarden.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {

    /** 原子自增浏览量并返回最新浏览量与点赞数（单次 SQL 往返）。 */
    @Select("UPDATE article SET view_count = COALESCE(view_count, 0) + 1 WHERE id = #{id} RETURNING view_count, COALESCE(likes_count, 0) AS likes_count")
    Map<String, Object> incrementViewCountAndGetStats(@Param("id") Long id);

    @Select("SELECT COALESCE(view_count, 0) AS view_count, COALESCE(likes_count, 0) AS likes_count FROM article WHERE id = #{id}")
    Map<String, Object> selectStats(@Param("id") Long id);

    @Select("UPDATE article SET view_count = COALESCE(view_count, 0) + 1 WHERE id = #{id} RETURNING view_count")
    Integer incrementViewCountAndGet(@Param("id") Long id);

    @Select("SELECT COALESCE(view_count, 0) FROM article WHERE id = #{id}")
    Integer selectViewCount(@Param("id") Long id);

    @Update("UPDATE article SET likes_count = GREATEST(COALESCE(likes_count, 0) + 1, 0) WHERE id = #{id}")
    int incrementLikes(@Param("id") Long id);

    @Update("UPDATE article SET likes_count = GREATEST(COALESCE(likes_count, 0) - 1, 0) WHERE id = #{id}")
    int decrementLikes(@Param("id") Long id);

    @Select("SELECT COALESCE(likes_count, 0) FROM article WHERE id = #{id}")
    Integer selectLikesCount(@Param("id") Long id);

    /** SQL 端去重聚合已发布文章标签，避免全表拉取数组到 JVM。 */
    @Select("<script>SELECT DISTINCT TRIM(tag) AS tag FROM article, unnest(tags) AS tag "
            + "WHERE is_published = TRUE AND tags IS NOT NULL AND TRIM(tag) &lt;&gt; '' "
            + "<if test='channel != null and channel != \"\"'>AND channel = #{channel} </if>"
            + "ORDER BY tag ASC</script>")
    List<String> selectDistinctTags(@Param("channel") String channel);

    /** SQL 端聚合后台概览统计，避免全表拉取所有文章到 JVM。 */
    @Select("SELECT COUNT(*) AS total_count, "
            + "COUNT(*) FILTER (WHERE is_published = TRUE) AS published_count, "
            + "COALESCE(SUM(view_count), 0) AS total_views, "
            + "COALESCE(SUM(likes_count), 0) AS total_likes "
            + "FROM article")
    Map<String, Object> selectAdminArticleAggregates();
}
