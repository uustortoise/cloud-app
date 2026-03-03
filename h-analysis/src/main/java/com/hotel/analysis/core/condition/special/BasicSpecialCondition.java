package com.hotel.analysis.core.condition.special;

import com.hotel.analysis.core.cache.EventDataWindows;
import com.hotel.analysis.core.condition.TimeRangeCondition;
import com.hotel.model.user.GroupEventStatus;
import lombok.Data;

import java.util.Calendar;
import java.util.Set;

@Data
public class BasicSpecialCondition implements ISpecialCondition {

    private String name;
    private TimeRangeCondition timeCondition;
    private Set<Integer> eventTypes;
    private LocationSpecialCondition preLocationType;
    private LocationSpecialCondition durationLocationType;
    //最小激活时长
    private long minActiveDuration;

    public boolean matches(GroupEventStatus status, EventDataWindows recentData, Calendar current) {
        int duration = status.getEventMetaData().getDuration(name, 0);
        if (preLocationType != null && duration == 0) {
            return preLocationType.matches(status, recentData, current);
        } else if (durationLocationType != null && !durationLocationType.matches(status, recentData, current)) {
            return false;
        }
        if (timeCondition != null) {
            return timeCondition.matchTime(current.getTime(), current.getTime());
        }
        return eventTypes == null || eventTypes.contains(recentData.getLastData().getEventType());
    }

}
