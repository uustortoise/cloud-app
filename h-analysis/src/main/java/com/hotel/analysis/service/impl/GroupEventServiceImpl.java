package com.hotel.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.GroupEventMapper;
import com.hotel.analysis.service.GroupEventService;
import com.hotel.model.user.GroupEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class GroupEventServiceImpl extends ServiceImpl<GroupEventMapper, GroupEvent>
        implements GroupEventService {
    @Override
    public List<GroupEvent> listByGroupId(Integer groupId, Date startTime, Date endTime) {
        LambdaQueryWrapper<GroupEvent> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupEvent::getGroupId, groupId);
        queryWrapper.ge(GroupEvent::getStartTime, startTime);
        queryWrapper.lt(GroupEvent::getStartTime, endTime);
        queryWrapper.orderByAsc(GroupEvent::getStartTime);
        return list(queryWrapper);
    }

    @Override
    public int removeByGroupId(Integer groupId, Date startTime, Date endTime) {
        LambdaQueryWrapper<GroupEvent> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupEvent::getGroupId, groupId);
        queryWrapper.ge(GroupEvent::getStartTime, startTime);
        queryWrapper.le(GroupEvent::getStartTime, endTime);
        return baseMapper.delete(queryWrapper);
    }
}
