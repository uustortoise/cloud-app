package com.hotel.analysis.core.condition.special;

import com.hotel.analysis.core.cache.EventDataWindows;
import com.hotel.model.user.GroupEventStatus;

import java.util.Calendar;

public class NotSpecialCondition implements ISpecialCondition {

    private final ISpecialCondition inner;

    public NotSpecialCondition(ISpecialCondition inner) {
        this.inner = inner;
    }

    @Override
    public boolean matches(GroupEventStatus status, EventDataWindows recentData, Calendar current) {
        return !inner.matches(status, recentData, current);
    }

}
