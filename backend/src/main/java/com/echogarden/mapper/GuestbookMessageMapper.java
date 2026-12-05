package com.echogarden.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.echogarden.entity.GuestbookMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface GuestbookMessageMapper extends BaseMapper<GuestbookMessage> {

    @Update("UPDATE guestbook_message SET likes_count = COALESCE(likes_count, 0) + 1 WHERE id = #{id}")
    int incrementLikes(@Param("id") Long id);
}
