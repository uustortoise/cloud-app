package com.hotel.manage.chat.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.chat.ChatMessage;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.result.ResponseResult;

public interface ChatMessageService extends IService<ChatMessage> {
    ResponseResult<Object> queryList(Integer pageNum, Integer size, GroupDataSearch search);
}
