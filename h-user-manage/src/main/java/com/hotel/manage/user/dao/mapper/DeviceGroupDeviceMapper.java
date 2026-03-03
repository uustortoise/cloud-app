package com.hotel.manage.user.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.model.user.Device;
import com.hotel.model.user.DeviceGroupDevice;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DeviceGroupDeviceMapper extends BaseMapper<DeviceGroupDevice> {
}
