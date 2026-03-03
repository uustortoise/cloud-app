package com.hotel.analysis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.DayIcope;

import java.util.Date;

public interface DayIcopeService extends IService<DayIcope> {
    DayIcope getDyaIcope(Integer groupId, Date date);
}
