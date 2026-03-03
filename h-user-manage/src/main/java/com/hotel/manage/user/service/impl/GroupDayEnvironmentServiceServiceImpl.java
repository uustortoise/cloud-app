package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.manage.user.dao.mapper.GroupEnvironmentMapper;
import com.hotel.manage.user.service.GroupDayEnvironmentService;
import com.hotel.model.user.GroupDayEnvironment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@Slf4j
public class GroupDayEnvironmentServiceServiceImpl extends ServiceImpl<GroupEnvironmentMapper, GroupDayEnvironment>
        implements GroupDayEnvironmentService {
    @Override
    public GroupDayEnvironment getGroupDayEnvironment(Integer groupId, Date date) {
        LambdaQueryWrapper<GroupDayEnvironment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupDayEnvironment::getGroupId, groupId);
        queryWrapper.eq(GroupDayEnvironment::getDate, date);
        return baseMapper.selectOne(queryWrapper);
    }
}
