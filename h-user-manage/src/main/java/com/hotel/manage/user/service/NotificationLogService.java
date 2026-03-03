package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.NotificationLog;

public interface NotificationLogService extends IService<NotificationLog> {
    QueryResult<NotificationLog> queryList(Integer pageNum, Integer size, GroupDataSearch search, Integer state, SFunction<NotificationLog, ?>... columns);
}
