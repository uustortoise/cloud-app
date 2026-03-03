package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.DayIcope;

import java.util.Date;
import java.util.List;

public interface DayIcopeService extends IService<DayIcope> {
    DayIcope getDayRangeAvgIcope(Integer groupId, Date date, int offset);
    List<DayIcope> listStepAvg(Integer groupId, Date startTime, Date endTime, int step);
}
