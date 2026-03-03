package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.manage.user.dao.mapper.GroupEventMapper;
import com.hotel.manage.user.service.GroupEventService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupEvent;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class GroupEventServiceImpl extends ServiceImpl<GroupEventMapper, GroupEvent>
        implements GroupEventService {
    @Override
    public ResponseResult<QueryResult<GroupEvent>> queryList(Integer pageNum, Integer size, GroupDataSearch search) {
        QueryResult<GroupEvent> queryResult = new QueryResult<>();
        if (size <= 0) {
            List<GroupEvent> list = querySearch(search, -1);
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<GroupEvent> page = PageHelper.startPage(pageNum, size)) {
                List<GroupEvent> list = querySearch(search, -1);
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @NotNull
    private List<GroupEvent> querySearch(GroupDataSearch search, int maxSize) {
        LambdaQueryWrapper<GroupEvent> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.orderByDesc(GroupEvent::getStartTime);
        if (search != null) {
            if (search.getGroupId() != null) {
                queryWrapper.eq(GroupEvent::getGroupId, search.getGroupId());
            }
            if (search.getStartTime() != null) {
                queryWrapper.ge(GroupEvent::getStartTime, search.getStartTime());
            }
            if (search.getEndTime() != null) {
                queryWrapper.le(GroupEvent::getStartTime, search.getEndTime());
            }
        }
        if (maxSize > 0) {
            queryWrapper.last("limit " + maxSize);
        }
        return baseMapper.selectList(queryWrapper);
    }

}
