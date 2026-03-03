package com.hotel.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.UserDeviceGroupMapper;
import com.hotel.analysis.service.UserDeviceGroupService;
import com.hotel.model.user.UserDeviceGroup;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class UserDeviceGroupServiceImpl extends ServiceImpl<UserDeviceGroupMapper, UserDeviceGroup> implements UserDeviceGroupService {

    @Override
    public UserDeviceGroup selectByUserId(Integer userId) {
        LambdaQueryWrapper<UserDeviceGroup> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserDeviceGroup::getUserId, userId);
        List<UserDeviceGroup> userDeviceGroup = baseMapper.selectList(queryWrapper);
        if (userDeviceGroup != null && !userDeviceGroup.isEmpty()) {
            return userDeviceGroup.get(0);
        }
        return null;
    }

    @Override
    public UserDeviceGroup selectByGroupId(Integer groupId) {
        LambdaQueryWrapper<UserDeviceGroup> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserDeviceGroup::getGroupId, groupId);
        List<UserDeviceGroup> userDeviceGroup = baseMapper.selectList(queryWrapper);
        if (userDeviceGroup != null && !userDeviceGroup.isEmpty()) {
            return userDeviceGroup.get(0);
        }
        return null;
    }
}
