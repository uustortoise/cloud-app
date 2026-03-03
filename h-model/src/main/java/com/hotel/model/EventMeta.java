package com.hotel.model;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.util.StdDateFormat;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class EventMeta {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
                .setDateFormat(new StdDateFormat().withColonInTimeZone(true));
    }

    private Map<String, Object> metaMap = new HashMap<>();
    private Map<String, Integer> durationMap = new HashMap<>();

    public void put(String key, Object value) {
        metaMap.put(key, value);
    }

    public Object get(String key) {
        return metaMap.get(key);
    }

    public Object remove(String key) {
        return metaMap.remove(key);
    }

    public Integer putDuration(String key, Integer value) {
        durationMap.put(key, value);
        return value;
    }

    public Integer getDuration(String key, int defaultValue) {
        return durationMap.getOrDefault(key, 0);
    }

    public Integer removeDuration(String key) {
        return durationMap.remove(key);
    }

    public Integer addDuration(String key, int value) {
        return durationMap.compute(key, (k, v) -> (v == null ? value : v + value));
    }

    public Integer addDuration(String key) {
        return addDuration(key, 1);
    }

    public String toJson() {
        try {
            return objectMapper.writeValueAsString(this);
        } catch (Exception e) {
            return null;
        }
    }

    public static EventMeta fromJson(String json) {
        try {
            return objectMapper.readValue(json, EventMeta.class);
        } catch (Exception e) {
            return new EventMeta();
        }
    }

}
