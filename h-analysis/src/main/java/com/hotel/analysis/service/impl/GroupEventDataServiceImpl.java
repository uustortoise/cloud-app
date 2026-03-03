package com.hotel.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.GroupEventDataMapper;
import com.hotel.analysis.service.GroupEventDataService;
import com.hotel.model.user.GroupEventData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Service
@Slf4j
public class GroupEventDataServiceImpl extends ServiceImpl<GroupEventDataMapper, GroupEventData>
        implements GroupEventDataService {

    @Override
    public Date getLastGroupAnalysisDataTime(Integer groupId) {
        QueryWrapper<GroupEventData> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("max(time) as time")
                .eq("group_id", groupId)
                .groupBy("group_id");
        // 查询结果
        List<Map<String, Object>> result = listMaps(queryWrapper);
        for (Map<String, Object> row : result) {
            Object maxTimestamp = row.get("time");
            if (maxTimestamp instanceof LocalDateTime) {
                Instant instant = ((LocalDateTime) maxTimestamp).atZone(ZoneId.systemDefault()).toInstant();
                return Date.from(instant);
            } else if (maxTimestamp instanceof Date) {
                return (Date) maxTimestamp;
            }
        }
        return null;
    }

    @Override
    public HashMap<String, GroupEventData> getGroupEventData(Integer groupId, SimpleDateFormat formatter, Date endTime, Integer preMinute) {
        QueryWrapper<GroupEventData> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("group_id", groupId);
        queryWrapper.ge("time", new Date(endTime.getTime() - preMinute * 60_000));
        queryWrapper.lt("time", endTime);
        List<GroupEventData> list = list(queryWrapper);
        HashMap<String, GroupEventData> result = new HashMap<>();
        for (GroupEventData groupEventData : list) {
            String time = formatter.format(groupEventData.getTime());
            result.put(time, groupEventData);
        }
        return result;
    }

    @Override
    public List<GroupEventData> getGroupEventData(Integer groupId, Date startTime, Date endTime) {
        LambdaQueryWrapper<GroupEventData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupEventData::getGroupId, groupId);
        queryWrapper.ge(GroupEventData::getTime, startTime);
        queryWrapper.lt(GroupEventData::getTime, endTime);
        queryWrapper.orderByAsc(GroupEventData::getTime);
        return list(queryWrapper);
    }

    @Override
    public int deleteGroupAnalysisData(Integer groupId, Date startTime, Date endTime) {
        QueryWrapper<GroupEventData> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("group_id", groupId);
        queryWrapper.ge("time", startTime);
        queryWrapper.le("time", endTime);
        return baseMapper.delete(queryWrapper);
    }

    @Override
    public int updateGroupAnalysisDataByGroupId(Integer groupId, Date time, String id, String name) {
        return updateGroupAnalysisDataByGroupId(groupId, time, id, name, null, false, null, false);
    }

    @Override
    public int updateGroupAnalysisDataByGroupId(Integer groupId, Date time, String id, String name, Integer eventType, boolean remove, Integer eventTypeEndMark, boolean removeEnd) {
        UpdateWrapper<GroupEventData> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("group_id", groupId);
        if (time != null) {
            updateWrapper.eq("time", time);
        }
        if (StringUtils.isNotBlank(id)) {
            updateWrapper.set("last_location_id", id);
        }
        if (StringUtils.isNotBlank(name)) {
            updateWrapper.set("last_location_name", name);
        }
        return updateEventType(updateWrapper, eventType, remove, eventTypeEndMark, removeEnd);
    }

    @Override
    public int updateRangeEventType(Integer groupId, Date startTime, Date endTime, Integer eventType, Boolean remove
            , Integer eventTypeEndMark, Boolean removeEnd) {
        UpdateWrapper<GroupEventData> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("group_id", groupId);
        updateWrapper.ge("time", startTime);
        updateWrapper.le("time", endTime);
        updateWrapper.set("last_location_id", "-1");
        return updateEventType(updateWrapper, eventType, remove, eventTypeEndMark, removeEnd);
    }

    private int updateEventType(UpdateWrapper<GroupEventData> updateWrapper, Integer eventType, Boolean remove, Integer eventTypeEndMark, Boolean removeEnd) {
        if (eventType != null) {
            if (remove) {
                updateWrapper.setSql("event_type = event_type & ?", ~eventType);
            } else {
                updateWrapper.setSql("event_type = COALESCE(event_type, 0) | ?", eventType);
            }
        }
        if (eventTypeEndMark != null) {
            if (removeEnd) {
                updateWrapper.setSql("event_type_end = COALESCE(event_type_end, 0) & ?", ~eventTypeEndMark);
            } else {
                updateWrapper.setSql("event_type_end = COALESCE(event_type_end, 0) | ?", eventTypeEndMark);
            }
        }
        return baseMapper.update(null, updateWrapper);
    }

}
