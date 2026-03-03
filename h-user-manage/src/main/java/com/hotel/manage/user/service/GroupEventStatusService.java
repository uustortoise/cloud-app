package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupEventData;
import com.hotel.model.user.GroupEventStatus;

import java.util.Date;
import java.util.List;

public interface GroupEventStatusService extends IService<GroupEventStatus> {
    ResponseResult<QueryResult<GroupEventStatus>> queryList(Integer pageNum, Integer size, GroupDataSearch search);
}
