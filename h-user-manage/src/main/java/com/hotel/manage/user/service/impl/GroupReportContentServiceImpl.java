package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.manage.user.dao.mapper.GroupReportMapper;
import com.hotel.manage.user.service.GroupReportContentService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupReportContent;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class GroupReportContentServiceImpl extends ServiceImpl<GroupReportMapper, GroupReportContent> implements GroupReportContentService {
    @Override
    public GroupReportContent getReport(Integer groupId, Byte reportType, Date date) {
        LambdaQueryWrapper<GroupReportContent> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupReportContent::getGroupId, groupId)
                .eq(GroupReportContent::getReportType, reportType);
        if (reportType == 1) {
            queryWrapper.eq(GroupReportContent::getReportDate, date);
        } else {
            queryWrapper.orderByDesc(GroupReportContent::getReportDate);
        }
        queryWrapper.last("limit 1");
        List<GroupReportContent> list = list(queryWrapper);
        if (list == null || list.isEmpty())
            return null;
        return list.get(0);
    }

    @Override
    public GroupReportContent getReport(GroupReportContent reportContent) {
        LambdaQueryWrapper<GroupReportContent> wrapper = new LambdaQueryWrapper<>();
        if (reportContent.getId() != null) {
            wrapper.eq(GroupReportContent::getId, reportContent.getId());
        }
        if (reportContent.getGroupId() != null) {
            wrapper.eq(GroupReportContent::getGroupId, reportContent.getGroupId());
        }
        if (reportContent.getReportType() != null) {
            wrapper.eq(GroupReportContent::getReportType, reportContent.getReportType());
        }
        if (reportContent.getReportDate() != null) {
            wrapper.eq(GroupReportContent::getReportDate, reportContent.getReportDate());
        }
        if (reportContent.getReportType() != null) {
            wrapper.eq(GroupReportContent::getReportType, reportContent.getReportType());
        }
        return this.getOne(wrapper, false);
    }

    @Override
    public ResponseResult<QueryResult<GroupReportContent>> queryList(Integer pageNum, Integer size, GroupDataSearch search) {
        QueryResult<GroupReportContent> queryResult = new QueryResult<>();
        if (size <= 0) {
            List<GroupReportContent> list = querySearch(search, -1);
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<GroupReportContent> page = PageHelper.startPage(pageNum, size)) {
                List<GroupReportContent> list = querySearch(search, -1);
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @NotNull
    private List<GroupReportContent> querySearch(GroupDataSearch search, int maxSize) {
        LambdaQueryWrapper<GroupReportContent> queryWrapper = Wrappers.lambdaQuery();

        queryWrapper.orderByDesc(GroupReportContent::getReportDate);

        if (search != null) {
            if (search.getGroupId() != null) {
                queryWrapper.eq(GroupReportContent::getGroupId, search.getGroupId());
            }
            if (search.getStartTime() != null) {
                queryWrapper.ge(GroupReportContent::getReportDate, search.getStartTime());
            }
            if (search.getEndTime() != null) {
                queryWrapper.le(GroupReportContent::getReportDate, search.getEndTime());
            }
            if (search.getType() != null) {
                queryWrapper.eq(GroupReportContent::getReportType, search.getType());
            }
        }

        if (maxSize > 0) {
            queryWrapper.last("limit " + maxSize);
        }
        return baseMapper.selectList(queryWrapper);
    }

}
