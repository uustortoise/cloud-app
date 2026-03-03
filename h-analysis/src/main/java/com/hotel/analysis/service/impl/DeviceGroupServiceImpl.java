package com.hotel.analysis.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.DeviceGroupMapper;
import com.hotel.analysis.service.DeviceGroupService;
import com.hotel.model.user.DeviceGroup;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DeviceGroupServiceImpl extends ServiceImpl<DeviceGroupMapper, DeviceGroup>
        implements DeviceGroupService {
}
