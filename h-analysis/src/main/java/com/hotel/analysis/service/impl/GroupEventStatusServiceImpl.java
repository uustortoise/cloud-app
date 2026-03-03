package com.hotel.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.GroupEventStatusMapper;
import com.hotel.analysis.service.GroupEventStatusService;
import com.hotel.model.user.GroupEventStatus;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class GroupEventStatusServiceImpl extends ServiceImpl<GroupEventStatusMapper, GroupEventStatus>
        implements GroupEventStatusService {
    @Override
    public List<GroupEventStatus> listByGroupId(Integer groupId) {
        LambdaQueryWrapper<GroupEventStatus> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupEventStatus::getGroupId, groupId);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public int removeByTime(Integer groupId, @NonNull Date startDate) {
        LambdaQueryWrapper<GroupEventStatus> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupEventStatus::getGroupId, groupId);
        queryWrapper.gt(GroupEventStatus::getUpdateTime, startDate);
        return baseMapper.delete(queryWrapper);
    }

}
