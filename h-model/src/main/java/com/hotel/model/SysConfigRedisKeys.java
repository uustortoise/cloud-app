package com.hotel.model;

public final class SysConfigRedisKeys {

    private SysConfigRedisKeys() {
    }

    public static final String PREFIX = "sys:config:";
    public static final String CHAT_SYSTEM_PROMPT = "chat.system.prompt";

    public static String key(String configKey) {
        return PREFIX + configKey;
    }
}
