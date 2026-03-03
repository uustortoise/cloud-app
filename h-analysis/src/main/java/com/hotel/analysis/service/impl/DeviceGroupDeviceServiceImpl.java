package com.hotel.analysis.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.DeviceGroupDeviceMapper;
import com.hotel.analysis.service.DeviceGroupDeviceService;
import com.hotel.model.user.DeviceGroupDevice;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DeviceGroupDeviceServiceImpl extends ServiceImpl<DeviceGroupDeviceMapper, DeviceGroupDevice>
        implements DeviceGroupDeviceService {
}
