package com.hotel.analysis.core.condition.special;

import com.hotel.analysis.core.cache.EventDataWindows;
import com.hotel.model.user.GroupEventStatus;

import java.util.Calendar;

public interface ISpecialCondition {
    boolean matches(GroupEventStatus status, EventDataWindows recentData, Calendar current);
}
