package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.manage.user.dao.mapper.GroupAnalysisDataMapper;
import com.hotel.manage.user.service.GroupEventDataService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupEventData;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class GroupEventDataServiceImpl extends ServiceImpl<GroupAnalysisDataMapper, GroupEventData>
        implements GroupEventDataService {

    @Override
    public ResponseResult<QueryResult<GroupEventData>> queryList(Integer pageNum, Integer size, GroupDataSearch search) {
        QueryResult<GroupEventData> queryResult = new QueryResult<>();
        if (size <= 0) {
            List<GroupEventData> list = querySearch(search, -1);
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<GroupEventData> page = PageHelper.startPage(pageNum, size)) {
                List<GroupEventData> list = querySearch(search, -1);
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @Override
    public List<GroupEventData> getLastTimeData(int deviceGroupId, int minutes) {
        LambdaQueryWrapper<GroupEventData> queryWrapper = Wrappers.<GroupEventData>lambdaQuery()
                .eq(GroupEventData::getGroupId, deviceGroupId)
                .orderByDesc(GroupEventData::getTime)
                .last("limit " + minutes);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<GroupEventData> getDayData(int deviceGroupId, Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        LambdaQueryWrapper<GroupEventData> queryWrapper = Wrappers.<GroupEventData>lambdaQuery()
                .eq(GroupEventData::getGroupId, deviceGroupId)
                .gt(GroupEventData::getTime, date)
                .lt(GroupEventData::getTime, calendar.getTime())
                .orderByDesc(GroupEventData::getTime);
        return baseMapper.selectList(queryWrapper);
    }

    @NotNull
    private List<GroupEventData> querySearch(GroupDataSearch search, int maxSize) {
        QueryWrapper<GroupEventData> queryWrapper = Wrappers.query();

        queryWrapper.orderByDesc("time");

        if (search != null) {
            if (search.getGroupId() != null) {
                queryWrapper.eq("group_id", search.getGroupId());
            }
            if (search.getStartTime() != null) {
                queryWrapper.ge("time", search.getStartTime());
            }
            if (search.getEndTime() != null) {
                queryWrapper.le("time", search.getEndTime());
            }
        }

        if (maxSize > 0) {
            queryWrapper.last("limit " + maxSize);
        }
        return baseMapper.selectList(queryWrapper);
    }

}
