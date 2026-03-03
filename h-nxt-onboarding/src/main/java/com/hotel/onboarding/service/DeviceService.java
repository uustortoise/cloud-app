package com.hotel.onboarding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.Device;

public interface DeviceService extends IService<Device> {
    void addDeviceIfNotExist(String deviceId);
}
