package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupReportContent;

import java.util.Date;

public interface GroupReportContentService extends IService<GroupReportContent> {
    GroupReportContent getReport(Integer groupId, Byte reportType, Date date);

    GroupReportContent getReport(GroupReportContent reportContent);

    ResponseResult<QueryResult<GroupReportContent>> queryList(Integer pageNum, Integer size, GroupDataSearch search);
}
