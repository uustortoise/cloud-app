package com.hotel.model.user.analysis;

import lombok.Getter;

@Getter
public enum SleepEventType {
    SLEEP(1, "睡眠"),
    STATIC(2, "静态使用"),
    SNORING(3, "鼻鼾"),
    TURN_AROUND(4, "小转身"),
    NORMAL(5, "正常使用/起身"),
    SLEEP_LIGHT(6, "开灯睡眠");

    private final int code;
    private final String label;

    SleepEventType(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int toEventType(RoomType RoomType) {
        return RoomType.getBaseCode() + EventCategory.SLEEP.getBaseCode() + code;
    }

    public static SleepEventType fromEventType(int eventType) {
        if (EventCategory.fromEventType(eventType) != EventCategory.SLEEP) {
            return null;
        }
        int subCode = eventType % 10_000;
        for (SleepEventType type : values()) {
            if (type.code == subCode) {
                return type;
            }
        }
        return null;
    }
}
