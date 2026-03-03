package com.hotel.manage.chat.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.chat.ChatSession;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.result.ResponseResult;

import java.util.List;

public interface ChatSessionService extends IService<ChatSession> {
    ChatSession createDailySession(Integer userId, Integer groupId, String channelId, String systemPrompt);

    ResponseResult<Object> queryList(Integer pageNum, Integer size, GroupDataSearch search);

    int nextSeq(Long sessionId);
}
