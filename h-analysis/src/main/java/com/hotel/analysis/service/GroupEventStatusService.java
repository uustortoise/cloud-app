package com.hotel.analysis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.GroupEventStatus;

import java.util.Date;
import java.util.List;

public interface GroupEventStatusService extends IService<GroupEventStatus> {
    List<GroupEventStatus> listByGroupId(Integer groupId);

    int removeByTime(Integer groupId, Date startDate);
}
