package com.echogarden.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.echogarden.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {

    /** 原子自增浏览量并返回自增后的准确值（RETURNING）。 */
    @Select("UPDATE article SET view_count = COALESCE(view_count, 0) + 1 WHERE id = #{id} RETURNING view_count")
    Integer incrementViewCountAndGet(@Param("id") Long id);

    @Select("SELECT COALESCE(view_count, 0) FROM article WHERE id = #{id}")
    Integer selectViewCount(@Param("id") Long id);
}
