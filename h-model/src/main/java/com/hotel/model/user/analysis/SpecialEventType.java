package com.hotel.model.user.analysis;

import lombok.Getter;

@Getter
public enum SpecialEventType {
    NORMAL(0, "正常使用"),
    GO_OUT(-1, "外出"),
    NOTIFY(-2, "通知类型");

    private final int code;
    private final String description;

    SpecialEventType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public static SpecialEventType fromCode(int code) {
        for (SpecialEventType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return null;
    }

}
