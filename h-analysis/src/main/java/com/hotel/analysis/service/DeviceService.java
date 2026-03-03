package com.hotel.analysis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.Device;

import java.util.List;

public interface DeviceService extends IService<Device> {
    List<Device> selectByDeviceGroupId(Integer groupId);
}
