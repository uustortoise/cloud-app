package com.hotel.analysis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.GroupDayIndex;

import java.util.Date;

public interface GroupDayIndexService extends IService<GroupDayIndex> {
    GroupDayIndex getGroupDayIndex(Integer groupId, Date date);
}
