package com.hotel.analysis.core.rule;

import com.hotel.analysis.core.condition.EventCondition;
import com.hotel.analysis.core.condition.EventNameCondition;
import lombok.Data;

import java.util.ArrayList;

@Data
public class EventRule {

    private final int eventType;
    private final ArrayList<EventCondition> eventConditions;
    private final ArrayList<EventNameCondition> eventNameConditions;

    public EventRule(int eventType) {
        this.eventType = eventType;
        this.eventConditions = new ArrayList<>();
        this.eventNameConditions = new ArrayList<>();
    }

    public void addEventCondition(EventCondition eventCondition) {
        this.eventConditions.add(eventCondition);
    }

    public void addEventNameCondition(EventNameCondition eventNameCondition) {
        this.eventNameConditions.add(eventNameCondition);
    }

    public float generateScore(long time) {
        float score = 0f;
        for (EventCondition condition : eventConditions) {
            float currentValue = (float) condition.getWindow().getPendingValue(time).orElse(0f);
            if (currentValue > 0) {
                if (condition.getOffset() > 0) {  //需要比较过去的数据
                    currentValue -= (float) condition.getWindow().getWindowValue(time, condition.getOffset()).orElse(0f);
                }
            }
            if (!Float.isNaN(condition.matches(currentValue))) {
                score = score + condition.getPercent();
            }
        }
        return score;
    }

    public int getEventTypeForTime(int hours) {
        for (EventNameCondition condition : eventNameConditions) {
            if (!Float.isNaN(condition.matches(hours))) {
                return condition.getEventType();
            }
        }
        return eventType;
    }

}
