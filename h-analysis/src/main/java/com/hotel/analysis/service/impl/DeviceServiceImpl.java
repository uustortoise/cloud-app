package com.hotel.analysis.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.DeviceMapper;
import com.hotel.analysis.service.DeviceService;
import com.hotel.model.user.Device;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements DeviceService {
    @Override
    public List<Device> selectByDeviceGroupId(Integer groupId) {
        return baseMapper.selectByDeviceGroupId(groupId);
    }
}
