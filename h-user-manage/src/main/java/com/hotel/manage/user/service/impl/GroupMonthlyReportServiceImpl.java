package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.manage.user.dao.mapper.GroupMonthlyReportMapper;
import com.hotel.manage.user.service.GroupMonthlyReportService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupMonthlyReport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class GroupMonthlyReportServiceImpl extends ServiceImpl<GroupMonthlyReportMapper, GroupMonthlyReport>
        implements GroupMonthlyReportService {
    @Override
    public GroupMonthlyReport getGroupMonthlyReport(Integer groupId, Date date) {
        LambdaQueryWrapper<GroupMonthlyReport> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupMonthlyReport::getGroupId, groupId);
        queryWrapper.eq(GroupMonthlyReport::getDate, date);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public ResponseResult<QueryResult<GroupMonthlyReport>> queryList(Integer pageNum, Integer size, GroupDataSearch search) {
        QueryResult<GroupMonthlyReport> queryResult = new QueryResult<>();
        if (size <= 0) {
            List<GroupMonthlyReport> list = querySearch(search, -1);
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<GroupMonthlyReport> page = PageHelper.startPage(pageNum, size)) {
                List<GroupMonthlyReport> list = querySearch(search, -1);
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @Override
    public List<GroupMonthlyReport> querySearch(GroupDataSearch search, int maxSize) {
        LambdaQueryWrapper<GroupMonthlyReport> queryWrapper = Wrappers.lambdaQuery();

        queryWrapper.orderByDesc(GroupMonthlyReport::getDate);

        if (search != null) {
            if (search.getGroupId() != null) {
                queryWrapper.eq(GroupMonthlyReport::getGroupId, search.getGroupId());
            }
            if (search.getStartTime() != null) {
                queryWrapper.ge(GroupMonthlyReport::getDate, search.getStartTime());
            }
            if (search.getEndTime() != null) {
                queryWrapper.le(GroupMonthlyReport::getDate, search.getEndTime());
            }
        }

        if (maxSize > 0) {
            queryWrapper.last("limit " + maxSize);
        }
        return baseMapper.selectList(queryWrapper);
    }
}
