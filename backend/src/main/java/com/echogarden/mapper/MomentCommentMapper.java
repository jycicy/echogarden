package com.echogarden.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.echogarden.entity.MomentComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MomentCommentMapper extends BaseMapper<MomentComment> {

    @Update("UPDATE moment_comment SET likes_count = GREATEST(COALESCE(likes_count, 0) + 1, 0) WHERE id = #{id}")
    int incrementLikes(@Param("id") Long id);

    @Update("UPDATE moment_comment SET likes_count = GREATEST(COALESCE(likes_count, 0) - 1, 0) WHERE id = #{id}")
    int decrementLikes(@Param("id") Long id);
}
