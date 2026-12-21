package com.echogarden.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.echogarden.entity.AcgItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AcgItemMapper extends BaseMapper<AcgItem> {

    /** 原子自增点赞数并返回最新值（避免并发读-改-写丢票）。 */
    @Select("UPDATE acg_item SET likes_count = COALESCE(likes_count, 0) + 1 WHERE id = #{id} RETURNING likes_count")
    Integer incrementLikesAndGet(@Param("id") Long id);
}
