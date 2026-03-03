package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupMonthlyReport;

import java.util.Date;
import java.util.List;

public interface GroupMonthlyReportService extends IService<GroupMonthlyReport> {
    GroupMonthlyReport getGroupMonthlyReport(Integer groupId, Date date);

    ResponseResult<QueryResult<GroupMonthlyReport>> queryList(Integer pageNum, Integer size, GroupDataSearch search);

    List<GroupMonthlyReport> querySearch(GroupDataSearch search, int maxSize);
}
