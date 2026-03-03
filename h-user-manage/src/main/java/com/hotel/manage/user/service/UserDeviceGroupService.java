package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.UserDeviceGroup;

public interface UserDeviceGroupService extends IService<UserDeviceGroup> {
    UserDeviceGroup selectByUserId(Integer userId);

    UserDeviceGroup selectByGroupId(Integer groupId);
}
