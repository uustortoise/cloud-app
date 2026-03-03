package com.hotel.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.GroupWeeklyReportMapper;
import com.hotel.analysis.service.GroupWeeklyReportService;
import com.hotel.model.user.GroupWeeklyReport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@Slf4j
public class GroupWeeklyReportServiceImpl extends ServiceImpl<GroupWeeklyReportMapper, GroupWeeklyReport>
        implements GroupWeeklyReportService {

    @Override
    public GroupWeeklyReport GroupWeeklyReport(Integer groupId, Date date) {
        LambdaQueryWrapper<GroupWeeklyReport> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupWeeklyReport::getGroupId, groupId);
        queryWrapper.eq(GroupWeeklyReport::getDate, date);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public int removeReport(Integer groupId, Date startTime, Date endTime) {
        LambdaQueryWrapper<GroupWeeklyReport> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupWeeklyReport::getGroupId, groupId);
        queryWrapper.ge(GroupWeeklyReport::getDate, startTime);
        queryWrapper.le(GroupWeeklyReport::getDate, endTime);
        return baseMapper.delete(queryWrapper);
    }

    @Override
    public int removeReport(Date startTime, Date endTime) {
        LambdaQueryWrapper<GroupWeeklyReport> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.ge(GroupWeeklyReport::getDate, startTime);
        queryWrapper.le(GroupWeeklyReport::getDate, endTime);
        return baseMapper.delete(queryWrapper);
    }

}
