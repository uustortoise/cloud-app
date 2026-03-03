package com.hotel.analysis.core.condition.special;

import com.hotel.analysis.core.cache.EventDataWindows;
import com.hotel.model.user.GroupEventStatus;

import java.util.Calendar;
import java.util.List;

public class AndSpecialCondition implements ISpecialCondition {

    private final List<ISpecialCondition> conditions;

    public AndSpecialCondition(List<ISpecialCondition> conditions) {
        this.conditions = conditions;
    }

    @Override
    public boolean matches(GroupEventStatus status, EventDataWindows recentData, Calendar current) {
        for (ISpecialCondition c : conditions) {
            if (!c.matches(status, recentData, current)) return false;
        }
        return true;
    }

}
