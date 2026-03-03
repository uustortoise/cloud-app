package com.hotel.analysis.core.condition.special;

import com.hotel.analysis.core.cache.EventDataWindows;
import com.hotel.model.user.GroupEventStatus;

import java.util.Calendar;
import java.util.List;

public class OrSpecialCondition implements ISpecialCondition {

    private final List<ISpecialCondition> conditions;

    public OrSpecialCondition(List<ISpecialCondition> conditions) {
        this.conditions = conditions;
    }

    @Override
    public boolean matches(GroupEventStatus status, EventDataWindows recentData, Calendar current) {
        for (ISpecialCondition condition : conditions) {
            if (condition.matches(status, recentData, current)) {
                return true;
            }
        }
        return false;
    }

}
