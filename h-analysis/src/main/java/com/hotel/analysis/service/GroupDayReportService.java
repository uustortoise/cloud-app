package com.hotel.analysis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.GroupDayReport;

import java.util.Date;
import java.util.List;

public interface GroupDayReportService extends IService<GroupDayReport> {
    GroupDayReport getGroupDayReport(Integer groupId, Date date);

    List<GroupDayReport> selectHistoryByGroupId(Integer groupId, Date startTime, int offsetDay);

    List<GroupDayReport> selectHistoryByGroupId(Integer groupId, Date startTime, Date endTime);

    int removeGroupDayReport(Integer groupId, Date startTime, Date endTime);
}
