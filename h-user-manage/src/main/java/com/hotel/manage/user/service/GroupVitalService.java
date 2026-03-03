package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupEvent;
import com.hotel.model.user.GroupVital;

public interface GroupVitalService extends IService<GroupVital> {

    GroupVital getLastByDeviceGroupIdAndChannel(Integer deviceGroupId, Integer channel);

    ResponseResult<QueryResult<GroupVital>> queryList(Integer pageNum, Integer size, GroupDataSearch search);
}
