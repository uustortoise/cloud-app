package com.hotel.analysis;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.util.StdDateFormat;
import com.hotel.analysis.core.condition.TimeRangeCondition;
import com.hotel.common.utils.JsonUtils;
import com.hotel.model.nxt.RawDataType;
import com.hotel.model.user.GroupConfig;
import com.hotel.model.user.GroupReportContent;
import com.hotel.model.user.analysis.EventCategory;
import com.hotel.model.user.analysis.RoomType;
import com.hotel.model.user.analysis.SleepEventType;
import com.hotel.model.user.analysis.SpecialEventType;
import org.checkerframework.checker.units.qual.A;

import java.util.ArrayList;
import java.util.HashSet;

public class GenerateConfig {

    public static final ObjectMapper mapper = new ObjectMapper();

    static {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
                .setDateFormat(new StdDateFormat().withColonInTimeZone(true))
                .setSerializationInclusion(JsonInclude.Include.NON_NULL); //不序列化null值
    }

    public static void main(String[] args) {
        GroupConfig groupConfig = sh_kl_home1();
        try {
            System.out.println(mapper.writeValueAsString(groupConfig));
            GroupConfig group = JsonUtils.toBean(mapper.writeValueAsString(groupConfig), GroupConfig.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
//        GroupReportContent groupReportContent = getGroupReportContent();
//        System.out.println(JsonUtils.toString(groupReportContent));
    }

    private static GroupReportContent getGroupReportContent() {
        GroupReportContent groupReportContent = new GroupReportContent();
        groupReportContent.setGroupId(9);
        groupReportContent.setReportType((byte) 2);
        groupReportContent.setSummary("");
        groupReportContent.setContent("根据您过去一个月的生活习惯数据分析，以下情况可能对健康造成影响：由于严重糖尿病和高血压病史，家中活动量不足且主要活动范围局限于客厅，每日平均外出时间仅约1小时，甚至有3天完全无外出，这不利于血糖和血压的控制。饮食方面，有3天早餐和5天午餐无煮食迹象且未外出，存在营养不规律的风险，可能引发低血糖或血糖波动。睡眠总时长虽充足，但过去一个月有2天睡眠少于6小时，可能影响生理机能。尽管睡眠期间无需如厕且不开灯，降低了跌倒风险，但每日平均洗手间使用次数仅1次，需关注水分摄取是否充足。建议增加轻度活动、规律进食并注意水分补充。");
        return groupReportContent;
    }

    private static GroupConfig home2() {
        GroupConfig groupConfig = new GroupConfig();
        groupConfig.setDevicesInfo(new ArrayList<>());

        GroupConfig.DeviceConfig device = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device);
        device.setDeviceId("100101f9b92f");
        device.setLocationType(RoomType.BEDROOM.getCode());
        device.setMinActiveValue(0.05f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs = new ArrayList<>();
        device.setRoomConfig(typeConfigs);
        typeConfigs.add(new GroupConfig.DeviceTypeConfig(800, null, "[0,80]", 0.7f, null, null));
        typeConfigs.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5]", 0.82f, 1, null));
        typeConfigs.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,17]", 0.4f, 1, null));
        ArrayList<GroupConfig.EventConfig> eventConfigs = new ArrayList<>();

        //睡眠事件
        GroupConfig.EventConfig sleepEvent = new GroupConfig.EventConfig();
        sleepEvent.setDefaultType(SleepEventType.SLEEP.toEventType(RoomType.BEDROOM));  //默认正常使用
        ArrayList<GroupConfig.EventType> eventTypes = new ArrayList<>();
        eventTypes.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[0,25]", 1.0f, null));
        eventTypes.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "[,5)", 1.0f, null));
        eventTypes.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,56)", 1.0f, null));
        sleepEvent.setEventTypes(eventTypes);
        sleepEvent.setEventNames(new ArrayList<>());
        eventConfigs.add(sleepEvent);

        //静态使用
        GroupConfig.EventConfig sleepEvent2 = new GroupConfig.EventConfig();
        sleepEvent2.setDefaultType(SleepEventType.STATIC.toEventType(RoomType.BEDROOM));  //默认正常使用
        ArrayList<GroupConfig.EventType> eventTypes2 = new ArrayList<>();
        eventTypes2.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[0,25]", 1.0f, null));
        eventTypes2.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "(5,]", 1.0f, null));
        eventTypes2.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,56)", 0.5f, null));
        sleepEvent2.setEventTypes(eventTypes2);
        sleepEvent2.setEventNames(new ArrayList<>());
        eventConfigs.add(sleepEvent2);

        //小转身
        GroupConfig.EventConfig sleepEvent3 = new GroupConfig.EventConfig();
        sleepEvent3.setDefaultType(SleepEventType.TURN_AROUND.toEventType(RoomType.BEDROOM));
        ArrayList<GroupConfig.EventType> eventTypes3 = new ArrayList<>();
        eventTypes3.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[25,50]", 2.0f, null));
        eventTypes3.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "(,5)", 0.5f, null));
        eventTypes3.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,]", 0.5f, null));
        sleepEvent3.setEventTypes(eventTypes3);
        sleepEvent3.setEventNames(new ArrayList<>());
        eventConfigs.add(sleepEvent3);

        //正常使用
        GroupConfig.EventConfig bedNormalEvent = new GroupConfig.EventConfig();
        bedNormalEvent.setDefaultType(RoomType.BEDROOM.getBaseCode());  //默认正常使用
        ArrayList<GroupConfig.EventType> eventTypes1 = new ArrayList<>();
        eventTypes1.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[50,]", 2.0f, null));
        eventTypes1.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "[5,]", 0.5f, null));
        eventTypes1.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,]", 0.5f, null));
        bedNormalEvent.setEventTypes(eventTypes1);
        bedNormalEvent.setEventNames(new ArrayList<>());
        eventConfigs.add(bedNormalEvent);

        device.setRoomEvent(eventConfigs);

        GroupConfig.DeviceConfig device2 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device2);
        device2.setDeviceId("100101f89a50");
        device2.setLocationType(RoomType.LIVING_ROOM.getCode());
        device2.setMinActiveValue(0.177f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs2 = new ArrayList<>();
        device2.setRoomConfig(typeConfigs2);
        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(800, null, "[10,323]", 0.6f, null, null));
        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5.1]", 0.4f, 1, null));
        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(904, null, "[12,85]", 0.4f, 1, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(101, null, "[19227.75,24876.32]", 0.2f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.4,6.9]", 0.15f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,1503]", 0.1f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,44]", 0.15f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(201, null, "[35.9,45.8]", 0.3f, null, null));

        GroupConfig.DeviceConfig device3 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device3);
        device3.setDeviceId("100101f99ce3");
        device3.setLocationType(RoomType.KITCHEN.getCode());
        device3.setMinActiveValue(0.28f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs3 = new ArrayList<>();
        device3.setRoomConfig(typeConfigs3);
        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(800, null, "[30,306]", 0.4f, null, null));
        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(701, null, "[0.01,0.8]", 0.5f, 1, null));
        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,118]", 0.2f, 1, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(101, null, "[25399.54,28891.916]", 0.2f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5.6]", 0.15f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,801]", 0.1f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,43]", 0.15f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(201, null, "[39.5,44.3]", 0.3f, null, null));

        GroupConfig.DeviceConfig device4 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device4);
        device4.setDeviceId("100101f9e02a");
        device4.setLocationType(RoomType.BATHROOM.getCode());
        device4.setMinActiveValue(0.095f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs4 = new ArrayList<>();
        device4.setRoomConfig(typeConfigs4);
        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(800, null, "[6,185]", 0.6f, null, null));
        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.96,5.36]", 0.7f, 1, null));
        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(904, null, "[40,250]", 0.3f, 1, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(101, null, "[13769.468,16267.451]", 0.2f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.1,5.6]", 0.15f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,42]", 0.15f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(201, null, "[33.6,51]", 0.3f, null, null));
        return groupConfig;
    }

    private static GroupConfig home3() {
        GroupConfig groupConfig = new GroupConfig();
        groupConfig.setDevicesInfo(new ArrayList<>());
        groupConfig.setSleepConfig(new ArrayList<>());
        groupConfig.setDayReport(new ArrayList<>());

        GroupConfig.DeviceConfig device = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device);
        device.setDeviceId("100101f9b92f");
        device.setLocationType(RoomType.BEDROOM.getCode());
        device.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs = new ArrayList<>();
        device.setRoomConfig(typeConfigs);
        typeConfigs.add(new GroupConfig.DeviceTypeConfig(800, null, "[10,60]", 0.7f, null, null));
//        typeConfigs.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5]", 0.82f, 1, null));
//        typeConfigs.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,17]", 0.4f, 1, null));
//        ArrayList<GroupConfig.EventConfig> eventConfigs = new ArrayList<>();

//        //睡眠事件
//        GroupConfig.EventConfig sleepEvent = new GroupConfig.EventConfig();
//        sleepEvent.setDefaultType(SleepEventType.SLEEP.toEventType(RoomType.BEDROOM));  //默认正常使用
//        ArrayList<GroupConfig.EventType> eventTypes = new ArrayList<>();
//        eventTypes.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[0,25]", 1.0f, null));
//        eventTypes.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "[,5)", 1.0f, null));
//        eventTypes.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,56)", 1.0f, null));
//        sleepEvent.setEventTypes(eventTypes);
//        sleepEvent.setEventNames(new ArrayList<>());
//        eventConfigs.add(sleepEvent);
//
//        //静态使用
//        GroupConfig.EventConfig sleepEvent2 = new GroupConfig.EventConfig();
//        sleepEvent2.setDefaultType(SleepEventType.STATIC.toEventType(RoomType.BEDROOM));  //默认正常使用
//        ArrayList<GroupConfig.EventType> eventTypes2 = new ArrayList<>();
//        eventTypes2.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[0,25]", 1.0f, null));
//        eventTypes2.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "(5,]", 1.0f, null));
//        eventTypes2.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,56)", 0.5f, null));
//        sleepEvent2.setEventTypes(eventTypes2);
//        sleepEvent2.setEventNames(new ArrayList<>());
//        eventConfigs.add(sleepEvent2);
//
//        //小转身
//        GroupConfig.EventConfig sleepEvent3 = new GroupConfig.EventConfig();
//        sleepEvent3.setDefaultType(SleepEventType.TURN_AROUND.toEventType(RoomType.BEDROOM));
//        ArrayList<GroupConfig.EventType> eventTypes3 = new ArrayList<>();
//        eventTypes3.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[25,50]", 2.0f, null));
//        eventTypes3.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "(,5)", 0.5f, null));
//        eventTypes3.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,]", 0.5f, null));
//        sleepEvent3.setEventTypes(eventTypes3);
//        sleepEvent3.setEventNames(new ArrayList<>());
//        eventConfigs.add(sleepEvent3);
//
//        //正常使用
//        GroupConfig.EventConfig bedNormalEvent = new GroupConfig.EventConfig();
//        bedNormalEvent.setDefaultType(RoomType.BEDROOM.getBaseCode());  //默认正常使用
//        ArrayList<GroupConfig.EventType> eventTypes1 = new ArrayList<>();
//        eventTypes1.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[50,]", 2.0f, null));
//        eventTypes1.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "[5,]", 0.5f, null));
//        eventTypes1.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,]", 0.5f, null));
//        bedNormalEvent.setEventTypes(eventTypes1);
//        bedNormalEvent.setEventNames(new ArrayList<>());
//        eventConfigs.add(bedNormalEvent);
//
//        device.setRoomEvent(eventConfigs);

        GroupConfig.DeviceConfig device2 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device2);
        device2.setDeviceId("100101f9a09d");
        device2.setLocationType(RoomType.LIVING_ROOM.getCode());
        device2.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs2 = new ArrayList<>();
        device2.setRoomConfig(typeConfigs2);
        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(800, null, "[2,60]", 0.7f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5.1]", 0.4f, 1, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(904, null, "[12,85]", 0.4f, 1, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(101, null, "[19227.75,24876.32]", 0.2f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.4,6.9]", 0.15f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,1503]", 0.1f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,44]", 0.15f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(201, null, "[35.9,45.8]", 0.3f, null, null));

        GroupConfig.DeviceConfig device3 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device3);
        device3.setDeviceId("100101f99ce3");
        device3.setLocationType(RoomType.KITCHEN.getCode());
        device3.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs3 = new ArrayList<>();
        device3.setRoomConfig(typeConfigs3);
        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(800, null, "[20,200]", 0.7f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(701, null, "[0.01,0.8]", 0.5f, 1, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,118]", 0.2f, 1, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(101, null, "[25399.54,28891.916]", 0.2f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5.6]", 0.15f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,801]", 0.1f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,43]", 0.15f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(201, null, "[39.5,44.3]", 0.3f, null, null));

        GroupConfig.DeviceConfig device4 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device4);
        device4.setDeviceId("100101f9e02a");
        device4.setLocationType(RoomType.BATHROOM.getCode());
        device4.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs4 = new ArrayList<>();
        device4.setRoomConfig(typeConfigs4);
        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(800, null, "[5,100]", 0.7f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.96,5.36]", 0.7f, 1, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(904, null, "[40,250]", 0.3f, 1, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(101, null, "[13769.468,16267.451]", 0.2f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.1,5.6]", 0.15f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,42]", 0.15f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(201, null, "[33.6,51]", 0.3f, null, null));

        GroupConfig.DeviceConfig device5 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device5);
        device5.setDeviceId("100101f89a50");
        device5.setLocationType(RoomType.ENTRANCE.getCode());
        device5.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs45 = new ArrayList<>();
        device5.setRoomConfig(typeConfigs45);
        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(800, null, "[5,100]", 0.7f, null, null));

        //煮食
        GroupConfig.DayReportEvent cookingReportEvent = new GroupConfig.DayReportEvent();
        cookingReportEvent.setEventType(EventCategory.COOK.toEventType(RoomType.KITCHEN));
        cookingReportEvent.setStartTimeExpr("[06:00,09:59];[11:00,14:00];[17:00,21:30]");
        groupConfig.getDayReport().add(cookingReportEvent);
        GroupConfig.DayReportEventCondition cookStart = new GroupConfig.DayReportEventCondition(800, RoomType.KITCHEN.getCode(), null, "(50,]", 8, null, null, 5, null);
        cookingReportEvent.setStartCondition(cookStart);

        //洗澡
        GroupConfig.DayReportEvent showerReportEvent = new GroupConfig.DayReportEvent();
        showerReportEvent.setEventType(EventCategory.SHOWER.toEventType(RoomType.BATHROOM));
        groupConfig.getDayReport().add(showerReportEvent);

        GroupConfig.CompositeConditionConfig showerStart = new GroupConfig.CompositeConditionConfig();
        showerReportEvent.setStartCondition(showerStart);
        showerStart.setLogicOp("and");
        showerStart.setConditions(new ArrayList<>());
        showerStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(RawDataType.MOTION, RoomType.BATHROOM.getCode(), null, "[40,]", null, null, 2, null, 5));
        showerStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(RawDataType.HUMIDITY, RoomType.BATHROOM.getCode(), "avg-percent", "(1.02,]", 120, null, 3, null, null));

        //睡眠
        GroupConfig.DayReportEvent sleepReportEvent = new GroupConfig.DayReportEvent();
        sleepReportEvent.setEventType(SleepEventType.SLEEP.toEventType(RoomType.BEDROOM));
//        sleepReportEvent.setStartTimeExpr("[20:00,+1d8:00]");
//        sleepReportEvent.setEndTimeExpr("[+1d4:30,+1d10:00]");
        groupConfig.getDayReport().add(sleepReportEvent);

        GroupConfig.CompositeConditionConfig sleepStart = new GroupConfig.CompositeConditionConfig();
        sleepReportEvent.setStartCondition(sleepStart);
        sleepStart.setLogicOp("and");
        sleepStart.setConditions(new ArrayList<>());
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BEDROOM.getCode(), null, "[10,]", null, null, null, null, 30));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BEDROOM.getCode(), null, "[,5)", null, null, 10, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.KITCHEN.getCode(), null, "[,20)", null, null, 20, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.LIVING_ROOM.getCode(), null, "[,20)", null, null, 20, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BATHROOM.getCode(), null, "[,20)", null, null, 20, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.ENTRANCE.getCode(), null, "[,20)", null, null, 20, null, null));

        GroupConfig.CompositeConditionConfig sleepEnd1 = new GroupConfig.CompositeConditionConfig();
        sleepEnd1.setLogicOp("or");
        sleepEnd1.setConditions(new ArrayList<>());
        sleepEnd1.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BEDROOM.getCode(), null, "[10,]", 0, 0, 10, null, null));

        GroupConfig.CompositeConditionConfig sleepEnd2 = new GroupConfig.CompositeConditionConfig();
        sleepEnd2.setLogicOp("or");
        sleepEnd2.setMinDurationMinutes(3);
        sleepEnd2.setConditions(new ArrayList<>());
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.KITCHEN.getCode(), null, "[50,]", null, null, null, null, null));
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.LIVING_ROOM.getCode(), null, "[50,]", null, null, null, null, null));
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BATHROOM.getCode(), null, "[50,]", null, null, null, null, null));
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.ENTRANCE.getCode(), null, "[50,]", null, null, null, null, null));

        GroupConfig.CompositeConditionConfig sleepEnd = new GroupConfig.CompositeConditionConfig();
        sleepReportEvent.setEndCondition(sleepEnd);
        sleepEnd.setLogicOp("or");
        sleepEnd.setConditions(new ArrayList<>());
        sleepEnd.getConditions().add(sleepEnd1);
        sleepEnd.getConditions().add(sleepEnd2);

        //睡眠额外配置
        GroupConfig.SleepConfig sleepConfig = new GroupConfig.SleepConfig();
        sleepConfig.setLocationType(RoomType.LIVING_ROOM.getCode());
        sleepConfig.setMinActiveValue(10f);
        groupConfig.getSleepConfig().add(sleepConfig);

        GroupConfig.SleepConfig sleepConfig2 = new GroupConfig.SleepConfig();
        sleepConfig2.setLocationType(RoomType.KITCHEN.getCode());
        sleepConfig2.setMinActiveValue(10f);
        groupConfig.getSleepConfig().add(sleepConfig2);

        GroupConfig.SleepConfig sleepConfig3 = new GroupConfig.SleepConfig();
        sleepConfig3.setLocationType(RoomType.BATHROOM.getCode());
        sleepConfig3.setMinActiveValue(10f);
        groupConfig.getSleepConfig().add(sleepConfig3);

        //特殊事件配置
        groupConfig.setSpecialEvents(new ArrayList<>());
        //外出
        GroupConfig.SpecialEvent goOutSpecialEvent = new GroupConfig.SpecialEvent();
        goOutSpecialEvent.setEventType(SpecialEventType.GO_OUT.getCode());
        groupConfig.getSpecialEvents().add(goOutSpecialEvent);
        goOutSpecialEvent.setStartCondition(new ArrayList<>());
        goOutSpecialEvent.setDurationCondition(new ArrayList<>());
        goOutSpecialEvent.setEndCondition(new ArrayList<>());

        GroupConfig.SpecialEventConditionConfig goOutStart = new GroupConfig.SpecialEventConditionConfig();
        goOutStart.setPreLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.ENTRANCE.getCode());
            }
        }));
        goOutStart.setDurationLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.NONE.getCode());
            }
        }));
        goOutStart.setMinActiveDuration(15);
        goOutSpecialEvent.getStartCondition().add(goOutStart);

        GroupConfig.SpecialEventConditionConfig goOutDuration = new GroupConfig.SpecialEventConditionConfig();
        goOutDuration.setDurationLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.NONE.getCode());
            }
        }));
        goOutSpecialEvent.getDurationCondition().add(goOutDuration);

        GroupConfig.SpecialEventConditionConfig goOutEnd = new GroupConfig.SpecialEventConditionConfig();
        goOutEnd.setDurationLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.ENTRANCE.getCode());
            }
        }));
        goOutEnd.setMinActiveDuration(1);
        goOutSpecialEvent.getEndCondition().add(goOutEnd);

        return groupConfig;
    }

    private static GroupConfig sh_kl_home1() {
        GroupConfig groupConfig = new GroupConfig();
        groupConfig.setDevicesInfo(new ArrayList<>());
        groupConfig.setSleepConfig(new ArrayList<>());
        groupConfig.setDayReport(new ArrayList<>());

        GroupConfig.DeviceConfig device = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device);
        device.setDeviceId("100101f88143");
        device.setLocationType(RoomType.BEDROOM.getCode());
        device.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs = new ArrayList<>();
        device.setRoomConfig(typeConfigs);
        typeConfigs.add(new GroupConfig.DeviceTypeConfig(800, null, "[20,60]", 0.7f, null, null));
//        typeConfigs.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5]", 0.82f, 1, null));
//        typeConfigs.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,17]", 0.4f, 1, null));
//        ArrayList<GroupConfig.EventConfig> eventConfigs = new ArrayList<>();

//        //睡眠事件
//        GroupConfig.EventConfig sleepEvent = new GroupConfig.EventConfig();
//        sleepEvent.setDefaultType(SleepEventType.SLEEP.toEventType(RoomType.BEDROOM));  //默认正常使用
//        ArrayList<GroupConfig.EventType> eventTypes = new ArrayList<>();
//        eventTypes.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[0,25]", 1.0f, null));
//        eventTypes.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "[,5)", 1.0f, null));
//        eventTypes.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,56)", 1.0f, null));
//        sleepEvent.setEventTypes(eventTypes);
//        sleepEvent.setEventNames(new ArrayList<>());
//        eventConfigs.add(sleepEvent);
//
//        //静态使用
//        GroupConfig.EventConfig sleepEvent2 = new GroupConfig.EventConfig();
//        sleepEvent2.setDefaultType(SleepEventType.STATIC.toEventType(RoomType.BEDROOM));  //默认正常使用
//        ArrayList<GroupConfig.EventType> eventTypes2 = new ArrayList<>();
//        eventTypes2.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[0,25]", 1.0f, null));
//        eventTypes2.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "(5,]", 1.0f, null));
//        eventTypes2.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,56)", 0.5f, null));
//        sleepEvent2.setEventTypes(eventTypes2);
//        sleepEvent2.setEventNames(new ArrayList<>());
//        eventConfigs.add(sleepEvent2);
//
//        //小转身
//        GroupConfig.EventConfig sleepEvent3 = new GroupConfig.EventConfig();
//        sleepEvent3.setDefaultType(SleepEventType.TURN_AROUND.toEventType(RoomType.BEDROOM));
//        ArrayList<GroupConfig.EventType> eventTypes3 = new ArrayList<>();
//        eventTypes3.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[25,50]", 2.0f, null));
//        eventTypes3.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "(,5)", 0.5f, null));
//        eventTypes3.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,]", 0.5f, null));
//        sleepEvent3.setEventTypes(eventTypes3);
//        sleepEvent3.setEventNames(new ArrayList<>());
//        eventConfigs.add(sleepEvent3);
//
//        //正常使用
//        GroupConfig.EventConfig bedNormalEvent = new GroupConfig.EventConfig();
//        bedNormalEvent.setDefaultType(RoomType.BEDROOM.getBaseCode());  //默认正常使用
//        ArrayList<GroupConfig.EventType> eventTypes1 = new ArrayList<>();
//        eventTypes1.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[50,]", 2.0f, null));
//        eventTypes1.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "[5,]", 0.5f, null));
//        eventTypes1.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,]", 0.5f, null));
//        bedNormalEvent.setEventTypes(eventTypes1);
//        bedNormalEvent.setEventNames(new ArrayList<>());
//        eventConfigs.add(bedNormalEvent);
//
//        device.setRoomEvent(eventConfigs);

        GroupConfig.DeviceConfig device2 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device2);
        device2.setDeviceId("100101f99f51");
        device2.setLocationType(RoomType.LIVING_ROOM.getCode());
        device2.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs2 = new ArrayList<>();
        device2.setRoomConfig(typeConfigs2);
        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(800, null, "[20,80]", 0.7f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5.1]", 0.4f, 1, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(904, null, "[12,85]", 0.4f, 1, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(101, null, "[19227.75,24876.32]", 0.2f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.4,6.9]", 0.15f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,1503]", 0.1f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,44]", 0.15f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(201, null, "[35.9,45.8]", 0.3f, null, null));

        GroupConfig.DeviceConfig device3 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device3);
        device3.setDeviceId("100101f9faed");
        device3.setLocationType(RoomType.KITCHEN.getCode());
        device3.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs3 = new ArrayList<>();
        device3.setRoomConfig(typeConfigs3);
        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(800, null, "[20,100]", 0.7f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(701, null, "[0.01,0.8]", 0.5f, 1, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,118]", 0.2f, 1, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(101, null, "[25399.54,28891.916]", 0.2f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5.6]", 0.15f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,801]", 0.1f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,43]", 0.15f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(201, null, "[39.5,44.3]", 0.3f, null, null));

        GroupConfig.DeviceConfig device4 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device4);
        device4.setDeviceId("100101f81e72");
        device4.setLocationType(RoomType.BATHROOM.getCode());
        device4.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs4 = new ArrayList<>();
        device4.setRoomConfig(typeConfigs4);
        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(800, null, "[20,80]", 0.7f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.96,5.36]", 0.7f, 1, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(904, null, "[40,250]", 0.3f, 1, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(101, null, "[13769.468,16267.451]", 0.2f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.1,5.6]", 0.15f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,42]", 0.15f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(201, null, "[33.6,51]", 0.3f, null, null));

        GroupConfig.DeviceConfig device5 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device5);
        device5.setDeviceId("100101f836e2");
        device5.setLocationType(RoomType.ENTRANCE.getCode());
        device5.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs5 = new ArrayList<>();
        device5.setRoomConfig(typeConfigs5);
        typeConfigs5.add(new GroupConfig.DeviceTypeConfig(800, null, "[20,100]", 0.7f, null, null));

        //煮食
        GroupConfig.DayReportEvent cookingReportEvent = new GroupConfig.DayReportEvent();
        cookingReportEvent.setEventType(EventCategory.COOK.toEventType(RoomType.KITCHEN));
        cookingReportEvent.setStartTimeExpr("[06:00,09:59];[11:00,14:00];[17:00,21:30]");
        groupConfig.getDayReport().add(cookingReportEvent);
        GroupConfig.DayReportEventCondition cookStart = new GroupConfig.DayReportEventCondition(800, RoomType.KITCHEN.getCode(), null, "(50,]", 8, null, null, 5, null);
        cookingReportEvent.setStartCondition(cookStart);

        //洗澡
        GroupConfig.DayReportEvent showerReportEvent = new GroupConfig.DayReportEvent();
        showerReportEvent.setEventType(EventCategory.SHOWER.toEventType(RoomType.BATHROOM));
        groupConfig.getDayReport().add(showerReportEvent);

        GroupConfig.CompositeConditionConfig showerStart = new GroupConfig.CompositeConditionConfig();
        showerReportEvent.setStartCondition(showerStart);
        showerStart.setLogicOp("and");
        showerStart.setConditions(new ArrayList<>());
        showerStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(RawDataType.MOTION, RoomType.BATHROOM.getCode(), null, "[40,]", null, null, 2, null, 5));
        showerStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(RawDataType.HUMIDITY, RoomType.BATHROOM.getCode(), "avg-percent", "(1.02,]", 120, null, 3, null, null));

        //睡眠
        GroupConfig.DayReportEvent sleepReportEvent = new GroupConfig.DayReportEvent();
        sleepReportEvent.setEventType(SleepEventType.SLEEP.toEventType(RoomType.BEDROOM));
//        sleepReportEvent.setStartTimeExpr("[20:00,+1d8:00]");
//        sleepReportEvent.setEndTimeExpr("[+1d4:30,+1d10:00]");
        groupConfig.getDayReport().add(sleepReportEvent);

        GroupConfig.CompositeConditionConfig sleepStart = new GroupConfig.CompositeConditionConfig();
        sleepReportEvent.setStartCondition(sleepStart);
        sleepStart.setLogicOp("and");
        sleepStart.setConditions(new ArrayList<>());
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BEDROOM.getCode(), null, "[10,]", null, null, null, null, 30));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BEDROOM.getCode(), null, "[,5)", null, null, 10, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.KITCHEN.getCode(), null, "[,20)", null, null, 20, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.LIVING_ROOM.getCode(), null, "[,20)", null, null, 20, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BATHROOM.getCode(), null, "[,20)", null, null, 20, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.ENTRANCE.getCode(), null, "[,20)", null, null, 20, null, null));

        GroupConfig.CompositeConditionConfig sleepEnd1 = new GroupConfig.CompositeConditionConfig();
        sleepEnd1.setLogicOp("or");
        sleepEnd1.setConditions(new ArrayList<>());
        sleepEnd1.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BEDROOM.getCode(), null, "[10,]", 0, 0, 10, null, null));

        GroupConfig.CompositeConditionConfig sleepEnd2 = new GroupConfig.CompositeConditionConfig();
        sleepEnd2.setLogicOp("or");
        sleepEnd2.setMinDurationMinutes(3);
        sleepEnd2.setConditions(new ArrayList<>());
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.KITCHEN.getCode(), null, "[50,]", null, null, null, null, null));
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.LIVING_ROOM.getCode(), null, "[50,]", null, null, null, null, null));
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BATHROOM.getCode(), null, "[50,]", null, null, null, null, null));
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.ENTRANCE.getCode(), null, "[50,]", null, null, null, null, null));

        GroupConfig.CompositeConditionConfig sleepEnd = new GroupConfig.CompositeConditionConfig();
        sleepReportEvent.setEndCondition(sleepEnd);
        sleepEnd.setLogicOp("or");
        sleepEnd.setConditions(new ArrayList<>());
        sleepEnd.getConditions().add(sleepEnd1);
        sleepEnd.getConditions().add(sleepEnd2);

        //睡眠额外配置
        GroupConfig.SleepConfig sleepConfig = new GroupConfig.SleepConfig();
        sleepConfig.setLocationType(RoomType.LIVING_ROOM.getCode());
        sleepConfig.setMinActiveValue(10f);
        groupConfig.getSleepConfig().add(sleepConfig);

        GroupConfig.SleepConfig sleepConfig2 = new GroupConfig.SleepConfig();
        sleepConfig2.setLocationType(RoomType.KITCHEN.getCode());
        sleepConfig2.setMinActiveValue(10f);
        groupConfig.getSleepConfig().add(sleepConfig2);

        GroupConfig.SleepConfig sleepConfig3 = new GroupConfig.SleepConfig();
        sleepConfig3.setLocationType(RoomType.BATHROOM.getCode());
        sleepConfig3.setMinActiveValue(10f);
        groupConfig.getSleepConfig().add(sleepConfig3);

        //特殊事件配置
        groupConfig.setSpecialEvents(new ArrayList<>());
        //外出
        GroupConfig.SpecialEvent goOutSpecialEvent = new GroupConfig.SpecialEvent();
        goOutSpecialEvent.setEventType(SpecialEventType.GO_OUT.getCode());
        groupConfig.getSpecialEvents().add(goOutSpecialEvent);
        goOutSpecialEvent.setStartCondition(new ArrayList<>());
        goOutSpecialEvent.setDurationCondition(new ArrayList<>());
        goOutSpecialEvent.setEndCondition(new ArrayList<>());

        GroupConfig.SpecialEventConditionConfig goOutStart = new GroupConfig.SpecialEventConditionConfig();
        goOutStart.setPreLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.ENTRANCE.getCode());
            }
        }));
        goOutStart.setDurationLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.NONE.getCode());
            }
        }));
        goOutStart.setMinActiveDuration(15);
        goOutSpecialEvent.getStartCondition().add(goOutStart);

        GroupConfig.SpecialEventConditionConfig goOutDuration = new GroupConfig.SpecialEventConditionConfig();
        goOutDuration.setDurationLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.NONE.getCode());
            }
        }));
        goOutSpecialEvent.getDurationCondition().add(goOutDuration);

        GroupConfig.SpecialEventConditionConfig goOutEnd = new GroupConfig.SpecialEventConditionConfig();
        goOutEnd.setDurationLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.ENTRANCE.getCode());
            }
        }));
        goOutEnd.setMinActiveDuration(1);
        goOutSpecialEvent.getEndCondition().add(goOutEnd);

        return groupConfig;
    }

    private static GroupConfig sh_kl_home2() {
        GroupConfig groupConfig = new GroupConfig();
        groupConfig.setDevicesInfo(new ArrayList<>());
        groupConfig.setSleepConfig(new ArrayList<>());
        groupConfig.setDayReport(new ArrayList<>());

        GroupConfig.DeviceConfig device = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device);
        device.setDeviceId("100101f84a8b");
        device.setLocationType(RoomType.BEDROOM.getCode());
        device.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs = new ArrayList<>();
        device.setRoomConfig(typeConfigs);
        typeConfigs.add(new GroupConfig.DeviceTypeConfig(800, null, "(2,200)", 1f, null, null));
//        typeConfigs.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5]", 0.82f, 1, null));
//        typeConfigs.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,17]", 0.4f, 1, null));
//        ArrayList<GroupConfig.EventConfig> eventConfigs = new ArrayList<>();

//        //睡眠事件
//        GroupConfig.EventConfig sleepEvent = new GroupConfig.EventConfig();
//        sleepEvent.setDefaultType(SleepEventType.SLEEP.toEventType(RoomType.BEDROOM));  //默认正常使用
//        ArrayList<GroupConfig.EventType> eventTypes = new ArrayList<>();
//        eventTypes.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[0,25]", 1.0f, null));
//        eventTypes.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "[,5)", 1.0f, null));
//        eventTypes.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,56)", 1.0f, null));
//        sleepEvent.setEventTypes(eventTypes);
//        sleepEvent.setEventNames(new ArrayList<>());
//        eventConfigs.add(sleepEvent);
//
//        //静态使用
//        GroupConfig.EventConfig sleepEvent2 = new GroupConfig.EventConfig();
//        sleepEvent2.setDefaultType(SleepEventType.STATIC.toEventType(RoomType.BEDROOM));  //默认正常使用
//        ArrayList<GroupConfig.EventType> eventTypes2 = new ArrayList<>();
//        eventTypes2.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[0,25]", 1.0f, null));
//        eventTypes2.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "(5,]", 1.0f, null));
//        eventTypes2.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,56)", 0.5f, null));
//        sleepEvent2.setEventTypes(eventTypes2);
//        sleepEvent2.setEventNames(new ArrayList<>());
//        eventConfigs.add(sleepEvent2);
//
//        //小转身
//        GroupConfig.EventConfig sleepEvent3 = new GroupConfig.EventConfig();
//        sleepEvent3.setDefaultType(SleepEventType.TURN_AROUND.toEventType(RoomType.BEDROOM));
//        ArrayList<GroupConfig.EventType> eventTypes3 = new ArrayList<>();
//        eventTypes3.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[25,50]", 2.0f, null));
//        eventTypes3.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "(,5)", 0.5f, null));
//        eventTypes3.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,]", 0.5f, null));
//        sleepEvent3.setEventTypes(eventTypes3);
//        sleepEvent3.setEventNames(new ArrayList<>());
//        eventConfigs.add(sleepEvent3);
//
//        //正常使用
//        GroupConfig.EventConfig bedNormalEvent = new GroupConfig.EventConfig();
//        bedNormalEvent.setDefaultType(RoomType.BEDROOM.getBaseCode());  //默认正常使用
//        ArrayList<GroupConfig.EventType> eventTypes1 = new ArrayList<>();
//        eventTypes1.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[50,]", 2.0f, null));
//        eventTypes1.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "[5,]", 0.5f, null));
//        eventTypes1.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,]", 0.5f, null));
//        bedNormalEvent.setEventTypes(eventTypes1);
//        bedNormalEvent.setEventNames(new ArrayList<>());
//        eventConfigs.add(bedNormalEvent);
//
//        device.setRoomEvent(eventConfigs);

        GroupConfig.DeviceConfig device2 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device2);
        device2.setDeviceId("100101f9c4fe");
        device2.setLocationType(RoomType.LIVING_ROOM.getCode());
        device2.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs2 = new ArrayList<>();
        device2.setRoomConfig(typeConfigs2);
        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(800, null, "(2,200)", 1f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5.1]", 0.4f, 1, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(904, null, "[12,85]", 0.4f, 1, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(101, null, "[19227.75,24876.32]", 0.2f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.4,6.9]", 0.15f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,1503]", 0.1f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,44]", 0.15f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(201, null, "[35.9,45.8]", 0.3f, null, null));

        GroupConfig.DeviceConfig device3 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device3);
        device3.setDeviceId("100101f92248");
        device3.setLocationType(RoomType.KITCHEN.getCode());
        device3.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs3 = new ArrayList<>();
        device3.setRoomConfig(typeConfigs3);
        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(800, null, "(2,200)", 1f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(701, null, "[0.01,0.8]", 0.5f, 1, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,118]", 0.2f, 1, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(101, null, "[25399.54,28891.916]", 0.2f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5.6]", 0.15f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,801]", 0.1f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,43]", 0.15f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(201, null, "[39.5,44.3]", 0.3f, null, null));

        GroupConfig.DeviceConfig device4 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device4);
        device4.setDeviceId("100101f9fe82");
        device4.setLocationType(RoomType.BATHROOM.getCode());
        device4.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs4 = new ArrayList<>();
        device4.setRoomConfig(typeConfigs4);
        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(800, null, "(2,200)", 1f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.96,5.36]", 0.7f, 1, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(904, null, "[40,250]", 0.3f, 1, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(101, null, "[13769.468,16267.451]", 0.2f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.1,5.6]", 0.15f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,42]", 0.15f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(201, null, "[33.6,51]", 0.3f, null, null));

        GroupConfig.DeviceConfig device5 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device5);
        device5.setDeviceId("100101f8e701");
        device5.setLocationType(RoomType.ENTRANCE.getCode());
        device5.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs5 = new ArrayList<>();
        device5.setRoomConfig(typeConfigs5);
        typeConfigs5.add(new GroupConfig.DeviceTypeConfig(800, null, "(2,200)", 1f, null, null));

        //煮食
        GroupConfig.DayReportEvent cookingReportEvent = new GroupConfig.DayReportEvent();
        cookingReportEvent.setEventType(EventCategory.COOK.toEventType(RoomType.KITCHEN));
        cookingReportEvent.setStartTimeExpr("[06:00,09:59];[11:00,14:00];[17:00,21:30]");
        groupConfig.getDayReport().add(cookingReportEvent);
        GroupConfig.DayReportEventCondition cookStart = new GroupConfig.DayReportEventCondition(800, RoomType.KITCHEN.getCode(), null, "(50,]", 8, null, null, 5, null);
        cookingReportEvent.setStartCondition(cookStart);

        //洗澡
        GroupConfig.DayReportEvent showerReportEvent = new GroupConfig.DayReportEvent();
        showerReportEvent.setEventType(EventCategory.SHOWER.toEventType(RoomType.BATHROOM));
        groupConfig.getDayReport().add(showerReportEvent);

        GroupConfig.CompositeConditionConfig showerStart = new GroupConfig.CompositeConditionConfig();
        showerReportEvent.setStartCondition(showerStart);
        showerStart.setLogicOp("and");
        showerStart.setConditions(new ArrayList<>());
        showerStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(RawDataType.MOTION, RoomType.BATHROOM.getCode(), null, "[40,]", null, null, 2, null, 5));
        showerStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(RawDataType.HUMIDITY, RoomType.BATHROOM.getCode(), "avg-percent", "(1.02,]", 120, null, 3, null, null));

        //睡眠
        GroupConfig.DayReportEvent sleepReportEvent = new GroupConfig.DayReportEvent();
        sleepReportEvent.setEventType(SleepEventType.SLEEP.toEventType(RoomType.BEDROOM));
//        sleepReportEvent.setStartTimeExpr("[20:00,+1d8:00]");
//        sleepReportEvent.setEndTimeExpr("[+1d4:30,+1d10:00]");
        groupConfig.getDayReport().add(sleepReportEvent);

        GroupConfig.CompositeConditionConfig sleepStart = new GroupConfig.CompositeConditionConfig();
        sleepReportEvent.setStartCondition(sleepStart);
        sleepStart.setLogicOp("and");
        sleepStart.setConditions(new ArrayList<>());
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BEDROOM.getCode(), null, "[10,]", null, null, null, null, 30));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BEDROOM.getCode(), null, "[,5)", null, null, 10, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.KITCHEN.getCode(), null, "[,20)", null, null, 20, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.LIVING_ROOM.getCode(), null, "[,20)", null, null, 20, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BATHROOM.getCode(), null, "[,20)", null, null, 20, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.ENTRANCE.getCode(), null, "[,20)", null, null, 20, null, null));

        GroupConfig.CompositeConditionConfig sleepEnd1 = new GroupConfig.CompositeConditionConfig();
        sleepEnd1.setLogicOp("or");
        sleepEnd1.setConditions(new ArrayList<>());
        sleepEnd1.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BEDROOM.getCode(), null, "[10,]", 0, 0, 10, null, null));

        GroupConfig.CompositeConditionConfig sleepEnd2 = new GroupConfig.CompositeConditionConfig();
        sleepEnd2.setLogicOp("or");
        sleepEnd2.setMinDurationMinutes(3);
        sleepEnd2.setConditions(new ArrayList<>());
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.KITCHEN.getCode(), null, "[50,]", null, null, null, null, null));
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.LIVING_ROOM.getCode(), null, "[50,]", null, null, null, null, null));
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BATHROOM.getCode(), null, "[50,]", null, null, null, null, null));
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.ENTRANCE.getCode(), null, "[50,]", null, null, null, null, null));

        GroupConfig.CompositeConditionConfig sleepEnd = new GroupConfig.CompositeConditionConfig();
        sleepReportEvent.setEndCondition(sleepEnd);
        sleepEnd.setLogicOp("or");
        sleepEnd.setConditions(new ArrayList<>());
        sleepEnd.getConditions().add(sleepEnd1);
        sleepEnd.getConditions().add(sleepEnd2);

        //睡眠额外配置
        GroupConfig.SleepConfig sleepConfig = new GroupConfig.SleepConfig();
        sleepConfig.setLocationType(RoomType.LIVING_ROOM.getCode());
        sleepConfig.setMinActiveValue(10f);
        groupConfig.getSleepConfig().add(sleepConfig);

        GroupConfig.SleepConfig sleepConfig2 = new GroupConfig.SleepConfig();
        sleepConfig2.setLocationType(RoomType.KITCHEN.getCode());
        sleepConfig2.setMinActiveValue(10f);
        groupConfig.getSleepConfig().add(sleepConfig2);

        GroupConfig.SleepConfig sleepConfig3 = new GroupConfig.SleepConfig();
        sleepConfig3.setLocationType(RoomType.BATHROOM.getCode());
        sleepConfig3.setMinActiveValue(10f);
        groupConfig.getSleepConfig().add(sleepConfig3);

        //特殊事件配置
        groupConfig.setSpecialEvents(new ArrayList<>());
        //外出
        GroupConfig.SpecialEvent goOutSpecialEvent = new GroupConfig.SpecialEvent();
        goOutSpecialEvent.setEventType(SpecialEventType.GO_OUT.getCode());
        groupConfig.getSpecialEvents().add(goOutSpecialEvent);
        goOutSpecialEvent.setStartCondition(new ArrayList<>());
        goOutSpecialEvent.setDurationCondition(new ArrayList<>());
        goOutSpecialEvent.setEndCondition(new ArrayList<>());

        GroupConfig.SpecialEventConditionConfig goOutStart = new GroupConfig.SpecialEventConditionConfig();
        goOutStart.setPreLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.ENTRANCE.getCode());
            }
        }));
        goOutStart.setDurationLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.NONE.getCode());
            }
        }));
        goOutStart.setMinActiveDuration(15);
        goOutSpecialEvent.getStartCondition().add(goOutStart);

        GroupConfig.SpecialEventConditionConfig goOutDuration = new GroupConfig.SpecialEventConditionConfig();
        goOutDuration.setDurationLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.NONE.getCode());
            }
        }));
        goOutSpecialEvent.getDurationCondition().add(goOutDuration);

        GroupConfig.SpecialEventConditionConfig goOutEnd = new GroupConfig.SpecialEventConditionConfig();
        goOutEnd.setDurationLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.ENTRANCE.getCode());
            }
        }));
        goOutEnd.setMinActiveDuration(1);
        goOutSpecialEvent.getEndCondition().add(goOutEnd);

        return groupConfig;
    }

    private static GroupConfig sh_kl_home3() {
        GroupConfig groupConfig = new GroupConfig();
        groupConfig.setDevicesInfo(new ArrayList<>());
        groupConfig.setSleepConfig(new ArrayList<>());
        groupConfig.setDayReport(new ArrayList<>());

        GroupConfig.DeviceConfig device = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device);
        device.setDeviceId("100101f9ab96");
        device.setLocationType(RoomType.BEDROOM.getCode());
        device.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs = new ArrayList<>();
        device.setRoomConfig(typeConfigs);
        typeConfigs.add(new GroupConfig.DeviceTypeConfig(800, null, "(2,200)", 1f, null, null));
//        typeConfigs.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5]", 0.82f, 1, null));
//        typeConfigs.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,17]", 0.4f, 1, null));
//        ArrayList<GroupConfig.EventConfig> eventConfigs = new ArrayList<>();

//        //睡眠事件
//        GroupConfig.EventConfig sleepEvent = new GroupConfig.EventConfig();
//        sleepEvent.setDefaultType(SleepEventType.SLEEP.toEventType(RoomType.BEDROOM));  //默认正常使用
//        ArrayList<GroupConfig.EventType> eventTypes = new ArrayList<>();
//        eventTypes.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[0,25]", 1.0f, null));
//        eventTypes.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "[,5)", 1.0f, null));
//        eventTypes.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,56)", 1.0f, null));
//        sleepEvent.setEventTypes(eventTypes);
//        sleepEvent.setEventNames(new ArrayList<>());
//        eventConfigs.add(sleepEvent);
//
//        //静态使用
//        GroupConfig.EventConfig sleepEvent2 = new GroupConfig.EventConfig();
//        sleepEvent2.setDefaultType(SleepEventType.STATIC.toEventType(RoomType.BEDROOM));  //默认正常使用
//        ArrayList<GroupConfig.EventType> eventTypes2 = new ArrayList<>();
//        eventTypes2.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[0,25]", 1.0f, null));
//        eventTypes2.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "(5,]", 1.0f, null));
//        eventTypes2.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,56)", 0.5f, null));
//        sleepEvent2.setEventTypes(eventTypes2);
//        sleepEvent2.setEventNames(new ArrayList<>());
//        eventConfigs.add(sleepEvent2);
//
//        //小转身
//        GroupConfig.EventConfig sleepEvent3 = new GroupConfig.EventConfig();
//        sleepEvent3.setDefaultType(SleepEventType.TURN_AROUND.toEventType(RoomType.BEDROOM));
//        ArrayList<GroupConfig.EventType> eventTypes3 = new ArrayList<>();
//        eventTypes3.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[25,50]", 2.0f, null));
//        eventTypes3.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "(,5)", 0.5f, null));
//        eventTypes3.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,]", 0.5f, null));
//        sleepEvent3.setEventTypes(eventTypes3);
//        sleepEvent3.setEventNames(new ArrayList<>());
//        eventConfigs.add(sleepEvent3);
//
//        //正常使用
//        GroupConfig.EventConfig bedNormalEvent = new GroupConfig.EventConfig();
//        bedNormalEvent.setDefaultType(RoomType.BEDROOM.getBaseCode());  //默认正常使用
//        ArrayList<GroupConfig.EventType> eventTypes1 = new ArrayList<>();
//        eventTypes1.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[50,]", 2.0f, null));
//        eventTypes1.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "[5,]", 0.5f, null));
//        eventTypes1.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,]", 0.5f, null));
//        bedNormalEvent.setEventTypes(eventTypes1);
//        bedNormalEvent.setEventNames(new ArrayList<>());
//        eventConfigs.add(bedNormalEvent);
//
//        device.setRoomEvent(eventConfigs);

        GroupConfig.DeviceConfig device2 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device2);
        device2.setDeviceId("100101f836c1");
        device2.setLocationType(RoomType.LIVING_ROOM.getCode());
        device2.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs2 = new ArrayList<>();
        device2.setRoomConfig(typeConfigs2);
        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(800, null, "(2,200)", 1f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5.1]", 0.4f, 1, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(904, null, "[12,85]", 0.4f, 1, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(101, null, "[19227.75,24876.32]", 0.2f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.4,6.9]", 0.15f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,1503]", 0.1f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,44]", 0.15f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(201, null, "[35.9,45.8]", 0.3f, null, null));

        GroupConfig.DeviceConfig device3 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device3);
        device3.setDeviceId("100101f9febd");
        device3.setLocationType(RoomType.KITCHEN.getCode());
        device3.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs3 = new ArrayList<>();
        device3.setRoomConfig(typeConfigs3);
        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(800, null, "(2,200)", 1f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(701, null, "[0.01,0.8]", 0.5f, 1, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,118]", 0.2f, 1, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(101, null, "[25399.54,28891.916]", 0.2f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5.6]", 0.15f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,801]", 0.1f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,43]", 0.15f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(201, null, "[39.5,44.3]", 0.3f, null, null));

        GroupConfig.DeviceConfig device4 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device4);
        device4.setDeviceId("100101f89f47");
        device4.setLocationType(RoomType.BATHROOM.getCode());
        device4.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs4 = new ArrayList<>();
        device4.setRoomConfig(typeConfigs4);
        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(800, null, "(2,200)", 1f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.96,5.36]", 0.7f, 1, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(904, null, "[40,250]", 0.3f, 1, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(101, null, "[13769.468,16267.451]", 0.2f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.1,5.6]", 0.15f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,42]", 0.15f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(201, null, "[33.6,51]", 0.3f, null, null));

        GroupConfig.DeviceConfig device5 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device5);
        device5.setDeviceId("100101f88d91");
        device5.setLocationType(RoomType.ENTRANCE.getCode());
        device5.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs5 = new ArrayList<>();
        device5.setRoomConfig(typeConfigs5);
        typeConfigs5.add(new GroupConfig.DeviceTypeConfig(800, null, "(2,200)", 1f, null, null));

        //煮食
        GroupConfig.DayReportEvent cookingReportEvent = new GroupConfig.DayReportEvent();
        cookingReportEvent.setEventType(EventCategory.COOK.toEventType(RoomType.KITCHEN));
        cookingReportEvent.setStartTimeExpr("[06:00,09:59];[11:00,14:00];[17:00,21:30]");
        groupConfig.getDayReport().add(cookingReportEvent);
        GroupConfig.DayReportEventCondition cookStart = new GroupConfig.DayReportEventCondition(800, RoomType.KITCHEN.getCode(), null, "(50,]", 8, null, null, 5, null);
        cookingReportEvent.setStartCondition(cookStart);

        //洗澡
        GroupConfig.DayReportEvent showerReportEvent = new GroupConfig.DayReportEvent();
        showerReportEvent.setEventType(EventCategory.SHOWER.toEventType(RoomType.BATHROOM));
        groupConfig.getDayReport().add(showerReportEvent);

        GroupConfig.CompositeConditionConfig showerStart = new GroupConfig.CompositeConditionConfig();
        showerReportEvent.setStartCondition(showerStart);
        showerStart.setLogicOp("and");
        showerStart.setConditions(new ArrayList<>());
        showerStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(RawDataType.MOTION, RoomType.BATHROOM.getCode(), null, "[40,]", null, null, 2, null, 5));
        showerStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(RawDataType.HUMIDITY, RoomType.BATHROOM.getCode(), "avg-percent", "(1.02,]", 120, null, 3, null, null));

        //睡眠
        GroupConfig.DayReportEvent sleepReportEvent = new GroupConfig.DayReportEvent();
        sleepReportEvent.setEventType(SleepEventType.SLEEP.toEventType(RoomType.BEDROOM));
//        sleepReportEvent.setStartTimeExpr("[20:00,+1d8:00]");
//        sleepReportEvent.setEndTimeExpr("[+1d4:30,+1d10:00]");
        groupConfig.getDayReport().add(sleepReportEvent);

        GroupConfig.CompositeConditionConfig sleepStart = new GroupConfig.CompositeConditionConfig();
        sleepReportEvent.setStartCondition(sleepStart);
        sleepStart.setLogicOp("and");
        sleepStart.setConditions(new ArrayList<>());
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BEDROOM.getCode(), null, "[10,]", null, null, null, null, 30));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BEDROOM.getCode(), null, "[,5)", null, null, 10, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.KITCHEN.getCode(), null, "[,20)", null, null, 20, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.LIVING_ROOM.getCode(), null, "[,20)", null, null, 20, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BATHROOM.getCode(), null, "[,20)", null, null, 20, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.ENTRANCE.getCode(), null, "[,20)", null, null, 20, null, null));

        GroupConfig.CompositeConditionConfig sleepEnd1 = new GroupConfig.CompositeConditionConfig();
        sleepEnd1.setLogicOp("or");
        sleepEnd1.setConditions(new ArrayList<>());
        sleepEnd1.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BEDROOM.getCode(), null, "[10,]", 0, 0, 10, null, null));

        GroupConfig.CompositeConditionConfig sleepEnd2 = new GroupConfig.CompositeConditionConfig();
        sleepEnd2.setLogicOp("or");
        sleepEnd2.setMinDurationMinutes(3);
        sleepEnd2.setConditions(new ArrayList<>());
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.KITCHEN.getCode(), null, "[50,]", null, null, null, null, null));
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.LIVING_ROOM.getCode(), null, "[50,]", null, null, null, null, null));
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BATHROOM.getCode(), null, "[50,]", null, null, null, null, null));
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.ENTRANCE.getCode(), null, "[50,]", null, null, null, null, null));

        GroupConfig.CompositeConditionConfig sleepEnd = new GroupConfig.CompositeConditionConfig();
        sleepReportEvent.setEndCondition(sleepEnd);
        sleepEnd.setLogicOp("or");
        sleepEnd.setConditions(new ArrayList<>());
        sleepEnd.getConditions().add(sleepEnd1);
        sleepEnd.getConditions().add(sleepEnd2);

        //睡眠额外配置
        GroupConfig.SleepConfig sleepConfig = new GroupConfig.SleepConfig();
        sleepConfig.setLocationType(RoomType.LIVING_ROOM.getCode());
        sleepConfig.setMinActiveValue(10f);
        groupConfig.getSleepConfig().add(sleepConfig);

        GroupConfig.SleepConfig sleepConfig2 = new GroupConfig.SleepConfig();
        sleepConfig2.setLocationType(RoomType.KITCHEN.getCode());
        sleepConfig2.setMinActiveValue(10f);
        groupConfig.getSleepConfig().add(sleepConfig2);

        GroupConfig.SleepConfig sleepConfig3 = new GroupConfig.SleepConfig();
        sleepConfig3.setLocationType(RoomType.BATHROOM.getCode());
        sleepConfig3.setMinActiveValue(10f);
        groupConfig.getSleepConfig().add(sleepConfig3);

        //特殊事件配置
        groupConfig.setSpecialEvents(new ArrayList<>());
        //外出
        GroupConfig.SpecialEvent goOutSpecialEvent = new GroupConfig.SpecialEvent();
        goOutSpecialEvent.setEventType(SpecialEventType.GO_OUT.getCode());
        groupConfig.getSpecialEvents().add(goOutSpecialEvent);
        goOutSpecialEvent.setStartCondition(new ArrayList<>());
        goOutSpecialEvent.setDurationCondition(new ArrayList<>());
        goOutSpecialEvent.setEndCondition(new ArrayList<>());

        GroupConfig.SpecialEventConditionConfig goOutStart = new GroupConfig.SpecialEventConditionConfig();
        goOutStart.setPreLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.ENTRANCE.getCode());
            }
        }));
        goOutStart.setDurationLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.NONE.getCode());
            }
        }));
        goOutStart.setMinActiveDuration(15);
        goOutSpecialEvent.getStartCondition().add(goOutStart);

        GroupConfig.SpecialEventConditionConfig goOutDuration = new GroupConfig.SpecialEventConditionConfig();
        goOutDuration.setDurationLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.NONE.getCode());
            }
        }));
        goOutSpecialEvent.getDurationCondition().add(goOutDuration);

        GroupConfig.SpecialEventConditionConfig goOutEnd = new GroupConfig.SpecialEventConditionConfig();
        goOutEnd.setDurationLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.ENTRANCE.getCode());
            }
        }));
        goOutEnd.setMinActiveDuration(1);
        goOutSpecialEvent.getEndCondition().add(goOutEnd);

        return groupConfig;
    }

    private static GroupConfig TESTHK_home1() {
        GroupConfig groupConfig = new GroupConfig();
        groupConfig.setDevicesInfo(new ArrayList<>());
        groupConfig.setSleepConfig(new ArrayList<>());
        groupConfig.setDayReport(new ArrayList<>());

        GroupConfig.DeviceConfig device = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device);
        device.setDeviceId("100101f8a4f4");
        device.setLocationType(RoomType.BEDROOM.getCode());
        device.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs = new ArrayList<>();
        device.setRoomConfig(typeConfigs);
        typeConfigs.add(new GroupConfig.DeviceTypeConfig(800, null, "(20,80)", 0.7f, null, null));
//        typeConfigs.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5]", 0.82f, 1, null));
//        typeConfigs.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,17]", 0.4f, 1, null));
//        ArrayList<GroupConfig.EventConfig> eventConfigs = new ArrayList<>();

//        //睡眠事件
//        GroupConfig.EventConfig sleepEvent = new GroupConfig.EventConfig();
//        sleepEvent.setDefaultType(SleepEventType.SLEEP.toEventType(RoomType.BEDROOM));  //默认正常使用
//        ArrayList<GroupConfig.EventType> eventTypes = new ArrayList<>();
//        eventTypes.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[0,25]", 1.0f, null));
//        eventTypes.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "[,5)", 1.0f, null));
//        eventTypes.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,56)", 1.0f, null));
//        sleepEvent.setEventTypes(eventTypes);
//        sleepEvent.setEventNames(new ArrayList<>());
//        eventConfigs.add(sleepEvent);
//
//        //静态使用
//        GroupConfig.EventConfig sleepEvent2 = new GroupConfig.EventConfig();
//        sleepEvent2.setDefaultType(SleepEventType.STATIC.toEventType(RoomType.BEDROOM));  //默认正常使用
//        ArrayList<GroupConfig.EventType> eventTypes2 = new ArrayList<>();
//        eventTypes2.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[0,25]", 1.0f, null));
//        eventTypes2.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "(5,]", 1.0f, null));
//        eventTypes2.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,56)", 0.5f, null));
//        sleepEvent2.setEventTypes(eventTypes2);
//        sleepEvent2.setEventNames(new ArrayList<>());
//        eventConfigs.add(sleepEvent2);
//
//        //小转身
//        GroupConfig.EventConfig sleepEvent3 = new GroupConfig.EventConfig();
//        sleepEvent3.setDefaultType(SleepEventType.TURN_AROUND.toEventType(RoomType.BEDROOM));
//        ArrayList<GroupConfig.EventType> eventTypes3 = new ArrayList<>();
//        eventTypes3.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[25,50]", 2.0f, null));
//        eventTypes3.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "(,5)", 0.5f, null));
//        eventTypes3.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,]", 0.5f, null));
//        sleepEvent3.setEventTypes(eventTypes3);
//        sleepEvent3.setEventNames(new ArrayList<>());
//        eventConfigs.add(sleepEvent3);
//
//        //正常使用
//        GroupConfig.EventConfig bedNormalEvent = new GroupConfig.EventConfig();
//        bedNormalEvent.setDefaultType(RoomType.BEDROOM.getBaseCode());  //默认正常使用
//        ArrayList<GroupConfig.EventType> eventTypes1 = new ArrayList<>();
//        eventTypes1.add(new GroupConfig.EventType(RawDataType.MOTION, null, "[50,]", 2.0f, null));
//        eventTypes1.add(new GroupConfig.EventType(RawDataType.LIGHT, null, "[5,]", 0.5f, null));
//        eventTypes1.add(new GroupConfig.EventType(RawDataType.SOUND, null, "[,]", 0.5f, null));
//        bedNormalEvent.setEventTypes(eventTypes1);
//        bedNormalEvent.setEventNames(new ArrayList<>());
//        eventConfigs.add(bedNormalEvent);
//
//        device.setRoomEvent(eventConfigs);

        GroupConfig.DeviceConfig device2 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device2);
        device2.setDeviceId("100101f8501e");
        device2.setLocationType(RoomType.LIVING_ROOM.getCode());
        device2.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs2 = new ArrayList<>();
        device2.setRoomConfig(typeConfigs2);
        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(800, null, "(20,80)", 0.7f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5.1]", 0.4f, 1, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(904, null, "[12,85]", 0.4f, 1, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(101, null, "[19227.75,24876.32]", 0.2f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.4,6.9]", 0.15f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,1503]", 0.1f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,44]", 0.15f, null, null));
//        typeConfigs2.add(new GroupConfig.DeviceTypeConfig(201, null, "[35.9,45.8]", 0.3f, null, null));

        GroupConfig.DeviceConfig device3 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device3);
        device3.setDeviceId("100101f9d0f5");
        device3.setLocationType(RoomType.KITCHEN.getCode());
        device3.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs3 = new ArrayList<>();
        device3.setRoomConfig(typeConfigs3);
        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(800, null, "(20,200)", 0.7f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(701, null, "[0.01,0.8]", 0.5f, 1, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,118]", 0.2f, 1, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(101, null, "[25399.54,28891.916]", 0.2f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.7,5.6]", 0.15f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(904, null, "[2,801]", 0.1f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,43]", 0.15f, null, null));
//        typeConfigs3.add(new GroupConfig.DeviceTypeConfig(201, null, "[39.5,44.3]", 0.3f, null, null));

        GroupConfig.DeviceConfig device4 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device4);
        device4.setDeviceId("100101f875fd");
        device4.setLocationType(RoomType.BATHROOM.getCode());
        device4.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs4 = new ArrayList<>();
        device4.setRoomConfig(typeConfigs4);
        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(800, null, "(20,100)", 0.7f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.96,5.36]", 0.7f, 1, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(904, null, "[40,250]", 0.3f, 1, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(101, null, "[13769.468,16267.451]", 0.2f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(701, null, "[4.1,5.6]", 0.15f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(501, null, "[25.8,42]", 0.15f, null, null));
//        typeConfigs4.add(new GroupConfig.DeviceTypeConfig(201, null, "[33.6,51]", 0.3f, null, null));

        GroupConfig.DeviceConfig device5 = new GroupConfig.DeviceConfig();
        groupConfig.getDevicesInfo().add(device5);
        device5.setDeviceId("100101f88124");
        device5.setLocationType(RoomType.ENTRANCE.getCode());
        device5.setMinActiveValue(0.02f);
        ArrayList<GroupConfig.DeviceTypeConfig> typeConfigs5 = new ArrayList<>();
        device5.setRoomConfig(typeConfigs5);
        typeConfigs5.add(new GroupConfig.DeviceTypeConfig(800, null, "(20,80)", 0.7f, null, null));

        //煮食
        GroupConfig.DayReportEvent cookingReportEvent = new GroupConfig.DayReportEvent();
        cookingReportEvent.setEventType(EventCategory.COOK.toEventType(RoomType.KITCHEN));
        cookingReportEvent.setStartTimeExpr("[06:00,09:59];[11:00,14:00];[17:00,21:30]");
        groupConfig.getDayReport().add(cookingReportEvent);
        GroupConfig.DayReportEventCondition cookStart = new GroupConfig.DayReportEventCondition(800, RoomType.KITCHEN.getCode(), null, "(50,]", 8, null, null, 5, null);
        cookingReportEvent.setStartCondition(cookStart);

        //洗澡
        GroupConfig.DayReportEvent showerReportEvent = new GroupConfig.DayReportEvent();
        showerReportEvent.setEventType(EventCategory.SHOWER.toEventType(RoomType.BATHROOM));
        groupConfig.getDayReport().add(showerReportEvent);

        GroupConfig.CompositeConditionConfig showerStart = new GroupConfig.CompositeConditionConfig();
        showerReportEvent.setStartCondition(showerStart);
        showerStart.setLogicOp("and");
        showerStart.setConditions(new ArrayList<>());
        showerStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(RawDataType.MOTION, RoomType.BATHROOM.getCode(), null, "[40,]", null, null, 2, null, 5));
        showerStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(RawDataType.HUMIDITY, RoomType.BATHROOM.getCode(), "avg-percent", "(1.02,]", 120, null, 3, null, null));

        //睡眠
        GroupConfig.DayReportEvent sleepReportEvent = new GroupConfig.DayReportEvent();
        sleepReportEvent.setEventType(SleepEventType.SLEEP.toEventType(RoomType.BEDROOM));
//        sleepReportEvent.setStartTimeExpr("[20:00,+1d8:00]");
//        sleepReportEvent.setEndTimeExpr("[+1d4:30,+1d10:00]");
        groupConfig.getDayReport().add(sleepReportEvent);

        GroupConfig.CompositeConditionConfig sleepStart = new GroupConfig.CompositeConditionConfig();
        sleepReportEvent.setStartCondition(sleepStart);
        sleepStart.setLogicOp("and");
        sleepStart.setConditions(new ArrayList<>());
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BEDROOM.getCode(), null, "[20,]", null, null, null, null, 30));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BEDROOM.getCode(), null, "[,10)", null, null, 10, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.KITCHEN.getCode(), null, "[,10)", null, null, 15, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.LIVING_ROOM.getCode(), null, "[,10)", null, null, 15, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BATHROOM.getCode(), null, "[,10)", null, null, 15, null, null));
        sleepStart.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.ENTRANCE.getCode(), null, "[,10)", null, null, 15, null, null));

        GroupConfig.CompositeConditionConfig sleepEnd1 = new GroupConfig.CompositeConditionConfig();
        sleepEnd1.setLogicOp("or");
        sleepEnd1.setConditions(new ArrayList<>());
        sleepEnd1.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BEDROOM.getCode(), null, "[30,]", 0, 0, 10, null, null));

        GroupConfig.CompositeConditionConfig sleepEnd2 = new GroupConfig.CompositeConditionConfig();
        sleepEnd2.setLogicOp("or");
        sleepEnd2.setMinDurationMinutes(3);
        sleepEnd2.setConditions(new ArrayList<>());
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.KITCHEN.getCode(), null, "[30,]", null, null, null, null, null));
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.LIVING_ROOM.getCode(), null, "[30,]", null, null, null, null, null));
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.BATHROOM.getCode(), null, "[30,]", null, null, null, null, null));
        sleepEnd2.getConditions()
                .add(new GroupConfig.DayReportEventCondition(800, RoomType.ENTRANCE.getCode(), null, "[30,]", null, null, null, null, null));

        GroupConfig.CompositeConditionConfig sleepEnd = new GroupConfig.CompositeConditionConfig();
        sleepReportEvent.setEndCondition(sleepEnd);
        sleepEnd.setLogicOp("or");
        sleepEnd.setConditions(new ArrayList<>());
        sleepEnd.getConditions().add(sleepEnd1);
        sleepEnd.getConditions().add(sleepEnd2);

        //睡眠额外配置
        GroupConfig.SleepConfig sleepConfig = new GroupConfig.SleepConfig();
        sleepConfig.setLocationType(RoomType.LIVING_ROOM.getCode());
        sleepConfig.setMinActiveValue(10f);
        groupConfig.getSleepConfig().add(sleepConfig);

        GroupConfig.SleepConfig sleepConfig2 = new GroupConfig.SleepConfig();
        sleepConfig2.setLocationType(RoomType.KITCHEN.getCode());
        sleepConfig2.setMinActiveValue(10f);
        groupConfig.getSleepConfig().add(sleepConfig2);

        GroupConfig.SleepConfig sleepConfig3 = new GroupConfig.SleepConfig();
        sleepConfig3.setLocationType(RoomType.BATHROOM.getCode());
        sleepConfig3.setMinActiveValue(10f);
        groupConfig.getSleepConfig().add(sleepConfig3);

        //特殊事件配置
        groupConfig.setSpecialEvents(new ArrayList<>());
        //外出
        GroupConfig.SpecialEvent goOutSpecialEvent = new GroupConfig.SpecialEvent();
        goOutSpecialEvent.setEventType(SpecialEventType.GO_OUT.getCode());
        groupConfig.getSpecialEvents().add(goOutSpecialEvent);
        goOutSpecialEvent.setStartCondition(new ArrayList<>());
        goOutSpecialEvent.setDurationCondition(new ArrayList<>());
        goOutSpecialEvent.setEndCondition(new ArrayList<>());

        GroupConfig.SpecialEventConditionConfig goOutStart = new GroupConfig.SpecialEventConditionConfig();
        goOutStart.setPreLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.ENTRANCE.getCode());
            }
        }));
        goOutStart.setDurationLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.NONE.getCode());
            }
        }));
        goOutStart.setMinActiveDuration(15);
        goOutSpecialEvent.getStartCondition().add(goOutStart);

        GroupConfig.SpecialEventConditionConfig goOutDuration = new GroupConfig.SpecialEventConditionConfig();
        goOutDuration.setDurationLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.NONE.getCode());
            }
        }));
        goOutSpecialEvent.getDurationCondition().add(goOutDuration);

        GroupConfig.SpecialEventConditionConfig goOutEnd = new GroupConfig.SpecialEventConditionConfig();
        goOutEnd.setDurationLocation(new GroupConfig.LocationSpecialConditionConfig(false, new HashSet<Integer>() {
            {
                add(RoomType.ENTRANCE.getCode());
            }
        }));
        goOutEnd.setMinActiveDuration(1);
        goOutSpecialEvent.getEndCondition().add(goOutEnd);

        return groupConfig;
    }

}
