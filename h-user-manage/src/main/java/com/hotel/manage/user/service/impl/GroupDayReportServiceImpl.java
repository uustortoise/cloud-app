package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.common.utils.TimeUtils;
import com.hotel.manage.user.dao.mapper.GroupDayReportMapper;
import com.hotel.manage.user.service.GroupDayReportService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupDayReport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
@Slf4j
public class GroupDayReportServiceImpl extends ServiceImpl<GroupDayReportMapper, GroupDayReport>
        implements GroupDayReportService {
    @Override
    public GroupDayReport getGroupDayReport(Integer groupId, Date date) {
        LambdaQueryWrapper<GroupDayReport> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupDayReport::getGroupId, groupId);
        queryWrapper.eq(GroupDayReport::getDate, date);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public ResponseResult<QueryResult<GroupDayReport>> queryList(Integer pageNum, Integer size, GroupDataSearch search) {
        QueryResult<GroupDayReport> queryResult = new QueryResult<>();
        if (size <= 0) {
            List<GroupDayReport> list = querySearch(search, -1);
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<GroupDayReport> page = PageHelper.startPage(pageNum, size)) {
                List<GroupDayReport> list = querySearch(search, -1);
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @Override
    public List<GroupDayReport> querySearch(GroupDataSearch search, int maxSize) {
        QueryWrapper<GroupDayReport> queryWrapper = Wrappers.query();

        queryWrapper.orderByDesc("date");

        if (search != null) {
            if (search.getGroupId() != null) {
                queryWrapper.eq("group_id", search.getGroupId());
            }
            if (search.getStartTime() != null) {
                queryWrapper.ge("date", search.getStartTime());
            }
            if (search.getEndTime() != null) {
                queryWrapper.le("date", search.getEndTime());
            }
        }

        if (maxSize > 0) {
            queryWrapper.last("limit " + maxSize);
        }
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<GroupDayReport> queryLastDays(Integer groupId, int days) {
        if (groupId == null || days <= 0) {
            return Collections.emptyList();
        }

        Calendar cal = Calendar.getInstance();
        TimeUtils.clearTime(cal);
        Date todayStart = cal.getTime();

        cal.add(Calendar.DAY_OF_MONTH, -days);
        Date startDate = cal.getTime();

        // 查询区间内真实存在的数据（不包含今天）
        List<GroupDayReport> existList = this.lambdaQuery()
                .eq(GroupDayReport::getGroupId, groupId)
                .ge(GroupDayReport::getDate, startDate)
                .lt(GroupDayReport::getDate, todayStart)
                .list();

        Map<String, GroupDayReport> dateMap = new HashMap<>();
        if (existList != null) {
            for (GroupDayReport r : existList) {
                if (r != null && r.getDate() != null) {
                    dateMap.put(TimeUtils.toDayKey(r.getDate()), r);
                }
            }
        }

        //严格补齐 days 天（最近在前）
        List<GroupDayReport> result = new ArrayList<>(days);
        Calendar dayCal = Calendar.getInstance();
        dayCal.setTime(todayStart);

        for (int i = 1; i <= days; i++) {
            dayCal.add(Calendar.DAY_OF_MONTH, -1);
            String key = TimeUtils.toDayKey(dayCal.getTime());
            result.add(dateMap.getOrDefault(key, null));
        }

        return result;
    }
}