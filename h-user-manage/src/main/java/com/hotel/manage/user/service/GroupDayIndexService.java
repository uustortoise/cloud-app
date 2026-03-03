package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.GroupDayIndex;

import java.util.Date;
import java.util.List;

public interface GroupDayIndexService extends IService<GroupDayIndex> {
    List<GroupDayIndex> getGroupDayIndex(Integer groupId, Date date, Date endTime);

    GroupDayIndex getAvgIndex(Integer groupId, Date start, Date end);

    GroupDayIndex getLastBefore(Integer groupId, Date endTime);
}
