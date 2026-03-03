package com.hotel.analysis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.GroupWeeklyReport;

import java.util.Date;

public interface GroupWeeklyReportService extends IService<GroupWeeklyReport> {

    GroupWeeklyReport GroupWeeklyReport(Integer groupId, Date date);

    int removeReport(Integer groupId, Date startTime, Date endTime);

    int removeReport(Date startTime, Date endTime);

}
