package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupEvent;

public interface GroupEventService extends IService<GroupEvent> {
    ResponseResult<QueryResult<GroupEvent>> queryList(Integer pageNum, Integer size, GroupDataSearch search);
}
