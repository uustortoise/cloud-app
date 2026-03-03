package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.manage.user.dao.mapper.GroupEventStatusMapper;
import com.hotel.manage.user.service.GroupEventStatusService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupEventStatus;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class GroupEventStatusServiceImpl extends ServiceImpl<GroupEventStatusMapper, GroupEventStatus>
        implements GroupEventStatusService {

    @Override
    public ResponseResult<QueryResult<GroupEventStatus>> queryList(Integer pageNum, Integer size, GroupDataSearch search) {
        QueryResult<GroupEventStatus> queryResult = new QueryResult<>();
        if (size <= 0) {
            List<GroupEventStatus> list = querySearch(search, -1);
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<GroupEventStatus> page = PageHelper.startPage(pageNum, size)) {
                List<GroupEventStatus> list = querySearch(search, -1);
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @NotNull
    private List<GroupEventStatus> querySearch(GroupDataSearch search, int maxSize) {
        LambdaQueryWrapper<GroupEventStatus> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.orderByDesc(GroupEventStatus::getStartTime);
        if (search != null) {
            if (search.getGroupId() != null) {
                queryWrapper.eq(GroupEventStatus::getGroupId, search.getGroupId());
            }
            if (search.getStartTime() != null) {
                queryWrapper.ge(GroupEventStatus::getStartTime, search.getStartTime());
            }
            if (search.getEndTime() != null) {
                queryWrapper.le(GroupEventStatus::getStartTime, search.getEndTime());
            }
            if (search.getType() != null) {
                queryWrapper.eq(GroupEventStatus::getEventType, search.getType());
            }
        }
        if (maxSize > 0) {
            queryWrapper.last("limit " + maxSize);
        }
        return baseMapper.selectList(queryWrapper);
    }

}
