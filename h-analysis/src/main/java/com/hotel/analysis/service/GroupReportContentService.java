package com.hotel.analysis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.GroupReportContent;

import java.util.Date;

public interface GroupReportContentService extends IService<GroupReportContent> {
    GroupReportContent getReport(Integer groupId, Byte reportType, Date date);
}
