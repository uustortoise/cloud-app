package com.hotel.manage.user.service;

import com.hotel.model.dto.IcopeRangeStat;

public interface IcopeRangeCacheService {

    IcopeRangeStat getRangeStat(int days);

    void refreshAllSafely();

}
