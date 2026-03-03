package com.hotel.analysis.core.model;

import com.hotel.analysis.core.condition.EventCondition;
import com.hotel.analysis.core.condition.EventNameCondition;
import com.hotel.analysis.core.condition.RoomCondition;
import com.hotel.analysis.core.rule.EventRule;
import com.hotel.analysis.core.rule.RoomRule;
import com.hotel.model.user.GroupConfig;
import com.hotel.model.user.analysis.RoomType;
import com.hotel.model.user.analysis.SpecialEventType;
import lombok.Data;
import lombok.ToString;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;

@Data
@ToString
public class RoomConfig {

    private RoomRule rule;
    private ArrayList<EventRule> eventRules;

    public RoomConfig(@NotNull RoomRule rule) {
        this.rule = rule;
        this.eventRules = new ArrayList<>();
    }

    public String getDeviceId() {
        return rule.getDeviceId();
    }

    public void addEventRule(EventRule eventRule) {
        if (eventRule == null) return;
        eventRules.add(eventRule);
    }

    public int getEventType(long time, int hours) {
        if (eventRules != null && !eventRules.isEmpty()) {
            EventRule maxEventRule = null;
            float score = 0;
            for (EventRule eventRule : eventRules) {
                float currentScore = eventRule.generateScore(time);
                if (currentScore > score) {
                    score = currentScore;
                    maxEventRule = eventRule;
                }
            }
            if (maxEventRule != null) {
                return maxEventRule.getEventTypeForTime(hours);
            }
        }
        return RoomType.formCode(rule.getRoomType()).getBaseCode();
    }

    public static RoomConfig toRoomConfig(GroupConfig.DeviceConfig deviceConfig) {
        if (deviceConfig == null || deviceConfig.getLocationType() == null
                || deviceConfig.getMinActiveValue() == null || deviceConfig.getMinActiveValue() <= 0) {
            return null;
        }
        RoomRule roomRule = new RoomRule(deviceConfig.getLocationType(), deviceConfig.getDeviceId(), deviceConfig.getMinActiveValue());
        RoomConfig roomConfig = new RoomConfig(roomRule);
        if (deviceConfig.getRoomConfig() == null) {
            deviceConfig.setRoomConfig(new ArrayList<>());
        }
        for (GroupConfig.DeviceTypeConfig typeConfig : deviceConfig.getRoomConfig()) {
            RoomCondition ruleCondition = RoomCondition.fromJson(
                    typeConfig.getSensorType(),
                    typeConfig.getCompareType(),
                    typeConfig.getRangeExpr(),
                    typeConfig.getPercent(),
                    typeConfig.getOffset(),
                    typeConfig.getOffsetPercent()
            );
            if (ruleCondition != null) {
                roomRule.addCondition(ruleCondition);
            }
        }
        if (deviceConfig.getRoomEvent() == null) {
            deviceConfig.setRoomEvent(new ArrayList<>());
        }
        for (GroupConfig.EventConfig eventConfig : deviceConfig.getRoomEvent()) {
            EventRule rule = new EventRule(eventConfig.getDefaultType());
            if (eventConfig.getEventTypes() == null) {
                eventConfig.setEventTypes(new ArrayList<>());
            }
            for (GroupConfig.EventType eventType : eventConfig.getEventTypes()) {
                EventCondition eventCondition = EventCondition.fromJson(eventType.getSensorType(), eventType.getCompareType(), eventType.getRangeExpr(), eventType.getPercent(), eventType.getOffset());
                if (eventCondition != null) {
                    rule.addEventCondition(eventCondition);
                }
            }
            if (eventConfig.getEventNames() == null) {
                eventConfig.setEventNames(new ArrayList<>());
            }
            for (GroupConfig.EventName eventName : eventConfig.getEventNames()) {
                EventNameCondition eventNameCondition = EventNameCondition.fromJson(eventName.getEventType(), eventName.getRangeExpr());
                if (eventNameCondition != null) {
                    rule.addEventNameCondition(eventNameCondition);
                }
            }
            roomConfig.addEventRule(rule);
        }
        return roomConfig;
    }

}
