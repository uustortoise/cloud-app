package com.hotel.analysis.event;

import com.hotel.analysis.core.condition.TimeRangeCondition;
import com.hotel.analysis.core.condition.special.BasicSpecialCondition;
import com.hotel.analysis.core.condition.special.LocationSpecialCondition;
import com.hotel.analysis.core.rule.SpecialEventRule;
import com.hotel.common.utils.TimeUtils;
import com.hotel.model.user.analysis.RoomType;
import com.hotel.model.user.analysis.SleepEventType;
import com.hotel.model.user.analysis.SpecialEventType;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.HashSet;
import java.util.Set;

@Deprecated
public class SleepEvent extends SpecialEventRule {

    private static final Set<Integer> requiresNotEventType = new HashSet<>();

    static {
        requiresNotEventType.add(SpecialEventType.GO_OUT.getCode());
    }

    public SleepEvent() {
        super(SleepEventType.SLEEP.toEventType(RoomType.BEDROOM));
        setRequiresNotState(requiresNotEventType);
        //开始判断
        BasicSpecialCondition startCondition = new BasicSpecialCondition();
        TimeRangeCondition startTimeRangeCondition = TimeRangeCondition.parseCompareExpression("[-4:00,8:00]"
                , true);
        startTimeRangeCondition.setListener(baseTime -> {
            Calendar c = Calendar.getInstance();
            c.setTime(baseTime);
            TimeUtils.clearTimeSaveHour(c);
            if (c.get(Calendar.HOUR_OF_DAY) < 8) {
                c.get(Calendar.HOUR_OF_DAY);
                c.add(Calendar.DAY_OF_MONTH, -1);
            }
            c.set(Calendar.HOUR_OF_DAY, 0);
            return c.getTime();
        });
        HashSet<Integer> startEventTypes = new HashSet<>();
        startEventTypes.add(SleepEventType.SLEEP.toEventType(RoomType.BEDROOM));
        startEventTypes.add(SleepEventType.SLEEP_LIGHT.toEventType(RoomType.BEDROOM));
        startCondition.setEventTypes(startEventTypes);
        startCondition.setMinActiveDuration(30);
        startCondition.setTimeCondition(startTimeRangeCondition);
        addStartCondition(startCondition);
        //结束判断
        BasicSpecialCondition endCondition1 = new BasicSpecialCondition();
        TimeRangeCondition endTimeRangeCondition = TimeRangeCondition.parseCompareExpression("[4:30,10:00]", true);
        endTimeRangeCondition.setListener(baseTime -> {
            Calendar c = Calendar.getInstance();
            c.setTime(baseTime);
            TimeUtils.clearTime(c);
            return c.getTime();
        });

        HashSet<Integer> endEventTypes = new HashSet<>();
        endEventTypes.add(SleepEventType.NORMAL.toEventType(RoomType.BEDROOM));
        endCondition1.setEventTypes(endEventTypes);
        endCondition1.setMinActiveDuration(5);
        endCondition1.setTimeCondition(endTimeRangeCondition);
        addEndCondition(endCondition1);

        BasicSpecialCondition endCondition2 = new BasicSpecialCondition();
        endCondition2.setMinActiveDuration(15);
        endCondition2.setTimeCondition(endTimeRangeCondition);
        HashSet<Integer> location = new HashSet<>();
        location.add(RoomType.BATHROOM.getCode());
        location.add(RoomType.LIVING_ROOM.getCode());
        location.add(RoomType.KITCHEN.getCode());
        LocationSpecialCondition locationSpecialCondition = new LocationSpecialCondition(location);
        endCondition2.setDurationLocationType(locationSpecialCondition);
        addEndCondition(endCondition2);

        BasicSpecialCondition endCondition3 = new BasicSpecialCondition();
        TimeRangeCondition endTimeRangeCondition2 = TimeRangeCondition.parseCompareExpression("[10:00,]", true);
        endTimeRangeCondition2.setListener(baseTime -> {
            Calendar c = Calendar.getInstance();
            c.setTime(baseTime);
            TimeUtils.clearTime(c);
            return c.getTime();
        });
        endCondition3.setMinActiveDuration(0);
        endCondition3.setTimeCondition(endTimeRangeCondition2);
        addEndCondition(endCondition3);
    }

}
