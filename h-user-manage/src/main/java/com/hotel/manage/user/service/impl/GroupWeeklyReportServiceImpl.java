package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.manage.user.dao.mapper.GroupWeeklyReportMapper;
import com.hotel.manage.user.service.GroupWeeklyReportService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupWeeklyReport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class GroupWeeklyReportServiceImpl extends ServiceImpl<GroupWeeklyReportMapper, GroupWeeklyReport>
        implements GroupWeeklyReportService {
    @Override
    public GroupWeeklyReport getGroupWeeklyReport(Integer groupId, Date date) {
        LambdaQueryWrapper<GroupWeeklyReport> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupWeeklyReport::getGroupId, groupId);
        queryWrapper.eq(GroupWeeklyReport::getDate, date);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public ResponseResult<QueryResult<GroupWeeklyReport>> queryList(Integer pageNum, Integer size, GroupDataSearch search) {
        QueryResult<GroupWeeklyReport> queryResult = new QueryResult<>();
        if (size <= 0) {
            List<GroupWeeklyReport> list = querySearch(search, -1);
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<GroupWeeklyReport> page = PageHelper.startPage(pageNum, size)) {
                List<GroupWeeklyReport> list = querySearch(search, -1);
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @Override
    public List<GroupWeeklyReport> querySearch(GroupDataSearch search, int maxSize) {
        LambdaQueryWrapper<GroupWeeklyReport> queryWrapper = Wrappers.lambdaQuery();

        queryWrapper.orderByDesc(GroupWeeklyReport::getDate);

        if (search != null) {
            if (search.getGroupId() != null) {
                queryWrapper.eq(GroupWeeklyReport::getGroupId, search.getGroupId());
            }
            if (search.getStartTime() != null) {
                queryWrapper.ge(GroupWeeklyReport::getDate, search.getStartTime());
            }
            if (search.getEndTime() != null) {
                queryWrapper.le(GroupWeeklyReport::getDate, search.getEndTime());
            }
        }

        if (maxSize > 0) {
            queryWrapper.last("limit " + maxSize);
        }
        return baseMapper.selectList(queryWrapper);
    }
}
