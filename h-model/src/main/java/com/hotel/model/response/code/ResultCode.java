package com.hotel.model.response.code;

/**
 * 响应状态码的顶级父接口
 */
public interface ResultCode {

    // 操作是否成功 --> true:成功 ; false:失败
    boolean success();

    // 操作状态码
    int code();

    // 提示信息
    String message();
}
