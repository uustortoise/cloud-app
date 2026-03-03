package com.hotel.model.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class GroupConfig {

    @JsonProperty("devicesInfo")
    ArrayList<DeviceConfig> devicesInfo;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class DeviceConfig {

        @JsonProperty("deviceId")
        private String deviceId;   //位置ID
        @JsonProperty("location")
        private Integer locationType;
        @JsonProperty("minActiveValue")
        private Float minActiveValue;      //最小活动值
        @JsonProperty("config")
        private ArrayList<DeviceTypeConfig> roomConfig;
        @JsonProperty("event")
        private ArrayList<EventConfig> roomEvent;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class DeviceTypeConfig {
        @JsonProperty("type")
        int sensorType;
        @JsonProperty("op")
        String compareType;
        @JsonProperty("range")
        String rangeExpr;
        @JsonProperty("p")
        Float percent;
        @JsonProperty("offset")
        Integer offset;
        @JsonProperty("p2")
        Float offsetPercent;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class EventConfig {
        @JsonProperty("defaultType")
        int defaultType;
        @JsonProperty("rules")
        ArrayList<EventType> eventTypes;
        @JsonProperty("names")
        ArrayList<EventName> eventNames;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class EventType {
        @JsonProperty("type")
        int sensorType;
        @JsonProperty("op")
        String compareType;
        @JsonProperty("range")
        String rangeExpr;
        @JsonProperty("p")
        Float percent;
        @JsonProperty("offset")
        Integer offset;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class EventName {
        @JsonProperty("type")
        int eventType;
        @JsonProperty("time")
        String rangeExpr;
    }

    @JsonTypeInfo(
            use = JsonTypeInfo.Id.DEDUCTION
    )
    @JsonSubTypes({
            @JsonSubTypes.Type(DayReportEventCondition.class),
            @JsonSubTypes.Type(CompositeConditionConfig.class)
    })
    public interface DayReportConditionConfig {
    }

    @JsonProperty("specialEvents")
    ArrayList<SpecialEvent> specialEvents;
    @JsonProperty("dayReport")
    ArrayList<DayReportEvent> dayReport;
    @JsonProperty("sleepConfig")
    ArrayList<SleepConfig> sleepConfig;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class SpecialEvent {
        @JsonProperty("eventType")
        int eventType;
        @JsonProperty("notMatchEndReset")
        Boolean notMatchEndReset;
        @JsonProperty("startConditions")
        ArrayList<SpecialEventConditionConfig> startCondition;
        @JsonProperty("durationConditions")
        ArrayList<SpecialEventConditionConfig> durationCondition;
        @JsonProperty("endConditions")
        ArrayList<SpecialEventConditionConfig> endCondition;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class SpecialEventConditionConfig {
        @JsonProperty("eventTypes")
        private Set<Integer> eventTypes;
        @JsonProperty("time")
        String TimeExpr;
        @JsonProperty("preLocation")
        LocationSpecialConditionConfig preLocation;
        @JsonProperty("durationLocation")
        LocationSpecialConditionConfig durationLocation;
        @JsonProperty("minActiveDuration")
        int minActiveDuration;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class LocationSpecialConditionConfig {
        @JsonProperty("not")
        boolean not = false;
        @JsonProperty("location")
        Set<Integer> location;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class DayReportEvent {
        @JsonProperty("type")
        int eventType;
        @JsonProperty("startCondition")
        DayReportConditionConfig startCondition;
        @JsonProperty("startTime")
        String startTimeExpr;
        @JsonProperty("endCondition")
        DayReportConditionConfig endCondition;
        @JsonProperty("endTime")
        String endTimeExpr;
        @JsonProperty("ignoreStart")
        Boolean ignoreStart;
        @JsonProperty("minDurationMinutes")
        Integer minDurationMinutes;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CompositeConditionConfig implements DayReportConditionConfig {
        @JsonProperty("op")
        String logicOp;
        @JsonProperty("conditions")
        List<DayReportConditionConfig> conditions;
        @JsonProperty("minDurationMinutes")
        Integer minDurationMinutes;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class DayReportEventCondition implements DayReportConditionConfig {
        @JsonProperty("type")
        int sensorType;
        @JsonProperty("location")
        private Integer locationType;
        @JsonProperty("op")
        String compareType;
        @JsonProperty("range")
        String rangeExpr;
        @JsonProperty("offset")
        Integer offset;
        @JsonProperty("diff")
        Integer diffOffset;
        @JsonProperty("duration")
        Integer durationMinutes;
        @JsonProperty("count")
        Integer count;
        @JsonProperty("remind")
        Integer remind;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class SleepConfig {
        @JsonProperty("location")
        private Integer locationType;
        @JsonProperty("minActiveValue")
        private Float minActiveValue;
    }

}