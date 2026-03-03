package com.hotel.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.GroupMonthlyReportMapper;
import com.hotel.analysis.service.GroupMonthlyReportService;
import com.hotel.model.user.GroupMonthlyReport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@Slf4j
public class GroupMonthlyReportServiceImpl extends ServiceImpl<GroupMonthlyReportMapper, GroupMonthlyReport>
        implements GroupMonthlyReportService {

    @Override
    public GroupMonthlyReport getReport(Integer groupId, Date date) {
        LambdaQueryWrapper<GroupMonthlyReport> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupMonthlyReport::getGroupId, groupId);
        queryWrapper.eq(GroupMonthlyReport::getDate, date);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public int removeReport(Integer groupId, Date startTime, Date endTime) {
        LambdaQueryWrapper<GroupMonthlyReport> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupMonthlyReport::getGroupId, groupId);
        queryWrapper.ge(GroupMonthlyReport::getDate, startTime);
        queryWrapper.le(GroupMonthlyReport::getDate, endTime);
        return baseMapper.delete(queryWrapper);
    }

    @Override
    public int removeReport(Date startTime, Date endTime) {
        LambdaQueryWrapper<GroupMonthlyReport> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.ge(GroupMonthlyReport::getDate, startTime);
        queryWrapper.le(GroupMonthlyReport::getDate, endTime);
        return baseMapper.delete(queryWrapper);
    }
}
