package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupEventData;

import java.util.Date;
import java.util.List;

public interface GroupEventDataService extends IService<GroupEventData> {
    ResponseResult<QueryResult<GroupEventData>> queryList(Integer pageNum, Integer size, GroupDataSearch search);

    List<GroupEventData> getLastTimeData(int deviceGroupId, int minutes);

    List<GroupEventData> getDayData(int deviceGroupId, Date date);
}
