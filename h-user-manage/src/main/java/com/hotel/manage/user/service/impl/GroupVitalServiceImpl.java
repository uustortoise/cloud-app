package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.manage.user.dao.mapper.GroupVitalMapper;
import com.hotel.manage.user.service.GroupVitalService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupVital;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class GroupVitalServiceImpl extends ServiceImpl<GroupVitalMapper, GroupVital> implements GroupVitalService {

    @Override
    public GroupVital getLastByDeviceGroupIdAndChannel(Integer deviceGroupId, Integer channel) {
        return lambdaQuery()
                .eq(GroupVital::getGroupId, deviceGroupId)
                .eq(GroupVital::getChannel, channel)
                .orderByDesc(GroupVital::getDate)
                .last("LIMIT 1")
                .one();
    }

    @Override
    public ResponseResult<QueryResult<GroupVital>> queryList(Integer pageNum, Integer size, GroupDataSearch search) {
        QueryResult<GroupVital> queryResult = new QueryResult<>();
        if (size <= 0) {
            List<GroupVital> list = querySearch(search, -1);
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<GroupVital> page = PageHelper.startPage(pageNum, size)) {
                List<GroupVital> list = querySearch(search, -1);
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    public List<GroupVital> querySearch(GroupDataSearch search, int maxSize) {
        LambdaQueryWrapper<GroupVital> queryWrapper = Wrappers.lambdaQuery();

        queryWrapper.orderByDesc(GroupVital::getDate);

        if (search != null) {
            if (search.getGroupId() != null) {
                queryWrapper.eq(GroupVital::getGroupId, search.getGroupId());
            }
            if (search.getChannel() != null) {
                queryWrapper.eq(GroupVital::getChannel, search.getChannel());
            }
            if (search.getStartTime() != null) {
                queryWrapper.ge(GroupVital::getDate, search.getStartTime());
            }
            if (search.getEndTime() != null) {
                queryWrapper.le(GroupVital::getDate, search.getEndTime());
            }
        }

        if (maxSize > 0) {
            queryWrapper.last("limit " + maxSize);
        }
        return baseMapper.selectList(queryWrapper);
    }

}
