package com.hotel.manage.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.model.chat.ChatMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
}
