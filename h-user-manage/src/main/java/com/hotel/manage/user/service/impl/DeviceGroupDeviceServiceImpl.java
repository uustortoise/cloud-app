package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.manage.user.dao.mapper.DeviceGroupDeviceMapper;
import com.hotel.manage.user.service.DeviceGroupDeviceService;
import com.hotel.model.user.DeviceGroupDevice;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DeviceGroupDeviceServiceImpl extends ServiceImpl<DeviceGroupDeviceMapper, DeviceGroupDevice>
        implements DeviceGroupDeviceService {

    @Override
    public int deleteByGroupId(Integer groupId) {
        return baseMapper.delete(new QueryWrapper<DeviceGroupDevice>()
                .eq("group_id", groupId));
    }

}
