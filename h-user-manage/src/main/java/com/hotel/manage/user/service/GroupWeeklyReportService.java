package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupWeeklyReport;

import java.util.Date;
import java.util.List;

public interface GroupWeeklyReportService extends IService<GroupWeeklyReport> {
    GroupWeeklyReport getGroupWeeklyReport(Integer groupId, Date date);

    ResponseResult<QueryResult<GroupWeeklyReport>> queryList(Integer pageNum, Integer size, GroupDataSearch search);

    List<GroupWeeklyReport> querySearch(GroupDataSearch search, int maxSize);
}
