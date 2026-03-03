package com.hotel.analysis.core.condition.special;

import com.hotel.analysis.core.cache.EventDataWindows;
import com.hotel.model.user.GroupEventStatus;
import com.hotel.model.user.analysis.RoomType;
import com.hotel.model.EventTypeResolver;

import java.util.Calendar;
import java.util.Set;

public class LocationSpecialCondition implements ISpecialCondition {

    private final Set<Integer> locationType;
    private final boolean not;

    public LocationSpecialCondition(Set<Integer> locationType) {
        this(locationType, false);
    }

    public LocationSpecialCondition(Set<Integer> locationType, boolean not) {
        this.locationType = locationType;
        this.not = not;
    }

    @Override
    public boolean matches(GroupEventStatus status, EventDataWindows recentData, Calendar current) {
        if (recentData == null || recentData.getLastData() == null) return false;

        RoomType recentLocation = EventTypeResolver.resolveLocation(recentData.getLastData().getEventType());
        if (recentLocation == null) return false;

        boolean contains = locationType.contains(recentLocation.getCode());
        return not != contains; // XOR逻辑
    }

    @Override
    public String toString() {
        return (not ? "NOT " : "") + "Location in " + locationType;
    }
}