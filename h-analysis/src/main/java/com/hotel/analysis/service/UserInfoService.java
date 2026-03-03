package com.hotel.analysis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.UserInfo;

import java.util.List;
import java.util.Set;

public interface UserInfoService extends IService<UserInfo> {
    List<UserInfo> getByUserId(Integer id);

    List<UserInfo> listByUserIds(Set<Integer> ids);
}
