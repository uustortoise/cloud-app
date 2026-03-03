package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.GroupDayEnvironment;

import java.util.Date;

public interface GroupDayEnvironmentService extends IService<GroupDayEnvironment> {
    GroupDayEnvironment getGroupDayEnvironment(Integer groupId, Date date);
}
