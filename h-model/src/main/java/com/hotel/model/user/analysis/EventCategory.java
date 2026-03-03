package com.hotel.model.user.analysis;

import lombok.Getter;

@Getter
public enum EventCategory {
    SLEEP(1, "睡眠"),
    SHOWER(2, "洗澡"),
    COOK(3, "做饭");

    private final int code;
    private final String label;

    EventCategory(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getBaseCode() {
        return code * 10_000;
    }

    public int toEventType(RoomType RoomType) {
        return RoomType.getBaseCode() + getBaseCode();
    }

    public static EventCategory fromEventType(int eventType) {
        int catCode = (eventType % 1_000_000) / 10_000;
        for (EventCategory cat : values()) {
            if (cat.code == catCode) {
                return cat;
            }
        }
        return null;
    }
}
