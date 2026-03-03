package com.hotel.common.utils;

import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

public class ValidateUtil {

    public static boolean passWord(String value) {
        return StringUtils.hasLength(value)
                && Pattern.matches("^(?!\\d+$)(?![a-zA-Z]+$)(?![^\\da-zA-Z]+$)([^\\u4e00-\\u9fa5\\s]){6,32}$", value);
    }

    public static boolean roleKey(String value) {
        return StringUtils.hasLength(value)
                && Pattern.matches("^[a-zA-Z]([a-zA-Z0-9]|_){4,19}$", value);
    }

    public static void main(String[] args) {
        System.out.printf(roleKey(null) + "");
    }

}
