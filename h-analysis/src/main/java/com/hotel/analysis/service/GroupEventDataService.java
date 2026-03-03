package com.hotel.analysis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.GroupEventData;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

public interface GroupEventDataService extends IService<GroupEventData> {
    Date getLastGroupAnalysisDataTime(Integer groupId);

    HashMap<String, GroupEventData> getGroupEventData(Integer groupId, SimpleDateFormat format, Date startTime, Integer preMinute);

    List<GroupEventData> getGroupEventData(Integer groupId, Date startTime, Date endTime);

    int deleteGroupAnalysisData(Integer groupId, Date startTime, Date endTime);

    int updateGroupAnalysisDataByGroupId(Integer groupId, Date time, String id, String name);

    int updateGroupAnalysisDataByGroupId(Integer groupId, Date time, String id, String name, Integer eventType, boolean remove, Integer eventTypeEndMark, boolean removeEnd);

    int updateRangeEventType(Integer groupId, Date startTime, Date endTime, Integer eventType, Boolean remove
            , Integer eventTypeEndMark, Boolean removeEnd);
}
