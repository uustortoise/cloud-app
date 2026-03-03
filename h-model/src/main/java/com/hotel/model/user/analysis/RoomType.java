package com.hotel.model.user.analysis;

import lombok.Getter;

@Getter
public enum RoomType {
    NONE(0, "无"),
    LIVING_ROOM(1, "客厅"),
    BEDROOM(2, "卧室"),
    KITCHEN(3, "厨房"),
    BATHROOM(4, "浴室"),
    ENTRANCE(5, "门口");

    private final int code;
    private final String label;

    RoomType(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getBaseCode() {
        return code * 1_000_000;
    }

    //
    public static RoomType fromEventType(int eventType) {
        int code = eventType / 1_000_000;
        return formCode(code);
    }

    public static RoomType formCode(int code) {
        for (RoomType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return RoomType.NONE;
    }

}
