package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.DeviceGroup;

public interface DeviceGroupService extends IService<DeviceGroup> {

    ResponseResult<QueryResult<DeviceGroup>> queryList(Integer pageNum, Integer size, DeviceGroup deviceGroup);

    ResponseResult<Object> addDeviceGroup(DeviceGroup deviceGroup);

    ResponseResult<Object> updateDeviceGroup(DeviceGroup deviceGroup);

    int deleteDeviceGroup(Integer id);

}
