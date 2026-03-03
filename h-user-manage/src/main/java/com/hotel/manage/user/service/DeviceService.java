package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Device;
import com.hotel.model.user.DeviceGroup;

import java.util.List;

public interface DeviceService extends IService<Device> {

    ResponseResult<QueryResult<Device>> queryList(Integer pageNum, Integer size, Device device);

    List<Device> selectByDeviceGroupId(Integer groupId);

}
