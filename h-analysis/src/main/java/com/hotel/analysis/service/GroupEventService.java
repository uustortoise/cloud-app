package com.hotel.analysis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.GroupEvent;

import java.util.Date;
import java.util.List;

public interface GroupEventService extends IService<GroupEvent> {
    List<GroupEvent> listByGroupId(Integer groupId, Date startTime, Date endTime);
    int removeByGroupId(Integer groupId, Date startTime, Date endTime);
}
