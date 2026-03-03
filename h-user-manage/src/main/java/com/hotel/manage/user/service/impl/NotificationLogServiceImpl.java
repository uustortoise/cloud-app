package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.manage.user.dao.mapper.KnowledgeMapper;
import com.hotel.manage.user.dao.mapper.NotificationLogMapper;
import com.hotel.manage.user.service.NotificationLogService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupEvent;
import com.hotel.model.user.NotificationLog;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class NotificationLogServiceImpl extends ServiceImpl<NotificationLogMapper, NotificationLog> implements NotificationLogService {

    @Override
    public QueryResult<NotificationLog> queryList(Integer pageNum, Integer size, GroupDataSearch search, Integer state, SFunction<NotificationLog, ?>... columns) {
        QueryResult<NotificationLog> queryResult = new QueryResult<>();
        if (size <= 0) {
            List<NotificationLog> list = querySearch(search, -1, state, columns);
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<NotificationLog> page = PageHelper.startPage(pageNum, size)) {
                List<NotificationLog> list = querySearch(search, -1, state, columns);
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return queryResult;
    }

    @NotNull
    private List<NotificationLog> querySearch(GroupDataSearch search, int maxSize, Integer state, SFunction<NotificationLog, ?>... columns) {
        LambdaQueryWrapper<NotificationLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(NotificationLog::getCreatedAt);
        if (columns != null && columns.length > 0) {
            queryWrapper.select(columns);
        }
        if (state != null) {
            queryWrapper.eq(NotificationLog::getStatus, state);
        }
        if (search != null) {
            if (search.getUserId() != null) {
                queryWrapper.eq(NotificationLog::getUserId, search.getUserId());
            }
            if (search.getGroupId() != null) {
                queryWrapper.eq(NotificationLog::getGroupId, search.getGroupId());
            }
            if (search.getStartTime() != null) {
                queryWrapper.ge(NotificationLog::getCreatedAt, search.getStartTime());
            }
            if (search.getEndTime() != null) {
                queryWrapper.ge(NotificationLog::getCreatedAt, search.getEndTime());
            }
            if (search.getLevel() != null) {
                queryWrapper.eq(NotificationLog::getLevel, search.getLevel());
            }
        }
        if (maxSize > 0) {
            queryWrapper.last("limit " + maxSize);
        }
        return baseMapper.selectList(queryWrapper);
    }

}
