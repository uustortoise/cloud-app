package com.hotel.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.UserInfoMapper;
import com.hotel.analysis.service.UserInfoService;
import com.hotel.model.user.UserInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements UserInfoService {

    @Override
    public List<UserInfo> getByUserId(Integer id) {
        if (id == null) {
            return null;
        }
        LambdaQueryWrapper<UserInfo> queryWrapper = new LambdaQueryWrapper<UserInfo>().eq(UserInfo::getUserId, id);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<UserInfo> listByUserIds(Set<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<UserInfo> queryWrapper = new LambdaQueryWrapper<UserInfo>().in(UserInfo::getUserId, ids);
        return baseMapper.selectList(queryWrapper);
    }

}
