package com.hotel.analysis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.GroupMonthlyReport;

import java.util.Date;

public interface GroupMonthlyReportService extends IService<GroupMonthlyReport> {

    GroupMonthlyReport getReport(Integer groupId, Date date);

    int removeReport(Integer groupId, Date startTime, Date endTime);

    int removeReport(Date startTime, Date endTime);

}
