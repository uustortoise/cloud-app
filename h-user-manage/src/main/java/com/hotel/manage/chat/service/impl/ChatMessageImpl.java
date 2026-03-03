package com.hotel.manage.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.manage.chat.mapper.ChatMessageMapper;
import com.hotel.manage.chat.service.ChatMessageService;
import com.hotel.model.chat.ChatMessage;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatMessageImpl extends ServiceImpl<ChatMessageMapper, ChatMessage>
        implements ChatMessageService {

    @Override
    public ResponseResult<Object> queryList(Integer pageNum, Integer size, GroupDataSearch search) {
        QueryResult<ChatMessage> queryResult = new QueryResult<>();
        if (size <= 0) {
            List<ChatMessage> list = querySearch(search, -1);
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<ChatMessage> page = PageHelper.startPage(pageNum, size)) {
                List<ChatMessage> list = querySearch(search, -1);
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @NotNull
    private List<ChatMessage> querySearch(GroupDataSearch search, int maxSize) {
        LambdaQueryWrapper<ChatMessage> queryWrapper = Wrappers.lambdaQuery();

        queryWrapper.orderByDesc(ChatMessage::getCreatedAt);

        if (search != null) {
            if (search.getSessionId() != null) {
                queryWrapper.eq(ChatMessage::getSessionId, search.getSessionId());
            }
            if (search.getStartTime() != null) {
                queryWrapper.ge(ChatMessage::getCreatedAt, search.getStartTime());
            }
            if (search.getEndTime() != null) {
                queryWrapper.le(ChatMessage::getCreatedAt, search.getEndTime());
            }
        }
        if (maxSize > 0) {
            queryWrapper.last("limit " + maxSize);
        }
        return baseMapper.selectList(queryWrapper);
    }

}
