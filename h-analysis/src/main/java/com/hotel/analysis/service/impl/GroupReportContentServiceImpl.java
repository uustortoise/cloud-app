package com.hotel.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.GroupReportMapper;
import com.hotel.analysis.service.GroupReportContentService;
import com.hotel.model.user.GroupReportContent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@Slf4j
public class GroupReportContentServiceImpl extends ServiceImpl<GroupReportMapper, GroupReportContent> implements GroupReportContentService {
    @Override
    public GroupReportContent getReport(Integer groupId, Byte reportType, Date date) {
        return this.getOne(
                new LambdaQueryWrapper<GroupReportContent>()
                        .eq(GroupReportContent::getGroupId, groupId)
                        .eq(GroupReportContent::getReportType, reportType)
                        .eq(GroupReportContent::getReportDate, date), false
        );
    }
}
