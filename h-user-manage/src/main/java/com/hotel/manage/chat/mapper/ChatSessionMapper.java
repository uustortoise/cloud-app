package com.hotel.manage.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.model.chat.ChatSession;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {
}
