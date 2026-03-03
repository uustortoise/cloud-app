package com.hotel.common.exception;

import com.hotel.model.response.code.ResultCode;

/**
 * 自定义异常抛出类
 */
public class ExceptionCast {

    // 使用此静态方法抛出异常
    public static void cast(ResultCode resultCode){
        throw new CustomException(resultCode);
    }
}
