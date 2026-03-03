package com.hotel.model;

import com.hotel.model.user.analysis.EventCategory;
import com.hotel.model.user.analysis.RoomType;
import com.hotel.model.user.analysis.SleepEventType;
import com.hotel.model.user.analysis.SpecialEventType;

public class EventTypeResolver {

    /**
     * 判断是否是特殊事件（负数）
     */
    public static boolean isSpecialEvent(int eventType) {
        return eventType < 0;
    }

    /**
     * 判断是否是普通事件（正数）
     */
    public static boolean isNormalEvent(int eventType) {
        return eventType >= 0;
    }

    /**
     * 解析特殊事件类型（如 -1 -> OUT_START）
     */
    public static SpecialEventType resolveSpecial(int eventType) {
        return SpecialEventType.fromCode(eventType);
    }

    /**
     * 解析房间类型（RoomType）
     */
    public static RoomType resolveLocation(int eventType) {
        if (isSpecialEvent(eventType)) return null;
        return RoomType.fromEventType(eventType);
    }

    /**
     * 解析事件大类（EventCategory）
     */
    public static EventCategory resolveCategory(int eventType) {
        if (isSpecialEvent(eventType)) return null;
        return EventCategory.fromEventType(eventType);
    }

    /**
     * 解析子事件类型（只支持 SLEEP 作为示例）
     * 返回 Object，需要你在业务侧强转
     */
    public static Object resolveSubEvent(int eventType) {
        if (isSpecialEvent(eventType)) return null;

        EventCategory category = resolveCategory(eventType);
        if (category == null) return null;

        switch (category) {
            case SLEEP:
                return SleepEventType.fromEventType(eventType);
            // case SHOWER:
            //     return ShowerEventType.fromEventType(eventType);
            // 可继续扩展
            default:
                return null;
        }
    }
}

