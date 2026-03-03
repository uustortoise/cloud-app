package com.hotel.common.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.util.StdDateFormat;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * toString：把一个对象序列化为String类型
 * toList：把一个json反序列化为List类型
 * - String json：要反序列化的json字符串
 * - Class eClass：集合中元素类型
 * toMap：把一个json反序列化为Map类型
 * - String json：要反序列化的json字符串
 * - Class kClass：集合中key的类型
 * - Class vClass：集合中value的类型
 * nativeRead：把json字符串反序列化，当反序列化的结果比较复杂时，通过这个方法转换
 * - String json：要反序列化的json字符串
 * - TypeReference<T> type：在传参时，需要传递TypeReference的匿名内部类，
 * 把要返回的类型写在TypeReference的泛型中，则返回的就是泛型中类型
 * List<User> users = JsonUtils.nativeRead(json, new TypeReference<List<User>>() {});
 */
public class JsonUtils {

    public static final ObjectMapper mapper = new ObjectMapper();
    public static final ObjectMapper mapper2 = new ObjectMapper();

    static {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
                .setDateFormat(new StdDateFormat().withColonInTimeZone(true));
    }

    public static String toString(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj.getClass() == String.class) {
            return (String) obj;
        }
        try {
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    public static <T> T toBean(String json, Class<T> tClass) throws JsonProcessingException {
        return mapper.readValue(json, tClass);
    }

    public static <E> List<E> toList(String json, Class<E> eClass) {
        try {
            return mapper.readValue(json, mapper.getTypeFactory().constructCollectionType(List.class, eClass));
        } catch (IOException e) {
            return null;
        }
    }

    public static <K, V> Map<K, V> toMap(String json, Class<K> kClass, Class<V> vClass) {
        try {
            return mapper.readValue(json, mapper.getTypeFactory().constructMapType(Map.class, kClass, vClass));
        } catch (Exception e) {
            return null;
        }
    }

    public static <T> T nativeRead(String json, TypeReference<T> type) {
        try {
            return mapper.readValue(json, type);
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * 将 Java 对象转换为 JSONObject
     *
     * @param object Java 对象
     * @return 转换后的 JSONObject
     */
    public static JSONObject toJSONObject(Object object) {
        try {
            if (object instanceof String) {
                String s = (String) object;
                // 先去掉外层多余的引号和转义
                while (s.startsWith("\"") && s.endsWith("\"")) {
                    s = s.substring(1, s.length() - 1);
                    // unescape 转义符（反斜杠）
                    s = s.replace("\\\"", "\"");
                    s = s.replace("\\\\", "\\");
                }
                return JSONObject.parseObject(s);
            } else {
                String jsonString = mapper.writeValueAsString(object);
                return JSONObject.parseObject(jsonString);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 将 Java 对象转换为 JsonArray
     *
     * @param object Java 对象
     * @return 转换后的 JSONObject
     */
    public static JSONArray toJSONArray(List<?> object) {
        try {
            String jsonString = mapper.writeValueAsString(object);
            return JSONArray.parseArray(jsonString);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 将 Java 对象转换为 JsonNode（如果需要使用 JsonNode）
     *
     * @param object Java 对象
     * @return 转换后的 JsonNode
     */
    public static JsonNode toJsonNode(Object object) {
        try {
            return mapper.valueToTree(object);
        } catch (Exception e) {
            return null;
        }
    }

}
