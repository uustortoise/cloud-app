package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupDayReport;

import java.util.Date;
import java.util.List;

public interface GroupDayReportService extends IService<GroupDayReport> {
    GroupDayReport getGroupDayReport(Integer groupId, Date date);

    ResponseResult<QueryResult<GroupDayReport>> queryList(Integer pageNum, Integer size, GroupDataSearch search);

    List<GroupDayReport> querySearch(GroupDataSearch search, int maxSize);

    List<GroupDayReport> queryLastDays(Integer groupId, int days);
}
