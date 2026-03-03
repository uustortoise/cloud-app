package com.hotel.analysis.core.rule;

import com.hotel.analysis.core.cache.EventDataWindows;
import com.hotel.model.user.GroupEventStatus;

import java.util.Calendar;
import java.util.Set;

public interface ISpecialEventRule {

    Integer getEventType();

    Set<Integer> getRequiresNotEventType();

    int getPriority();

    boolean isNotify();

    boolean notMatchEndReset();

    SpecialEventMatchResult startMatches(GroupEventStatus status, EventDataWindows recentData, Calendar current);

    SpecialEventMatchResult durationMatches(GroupEventStatus status, EventDataWindows recentData, Calendar current);

    SpecialEventMatchResult endMatches(GroupEventStatus status, EventDataWindows recentData, Calendar current);

}
