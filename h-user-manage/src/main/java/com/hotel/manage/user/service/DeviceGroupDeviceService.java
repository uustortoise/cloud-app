package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.DeviceGroupDevice;

public interface DeviceGroupDeviceService extends IService<DeviceGroupDevice> {

    int deleteByGroupId(Integer groupId);
}
