package com.hotel.common.exception;

import com.hotel.model.response.code.ResultCode;
import lombok.Getter;

/**
 * 自定义异常类-->可预知的异常处理
 */
@Getter
public class CustomException extends RuntimeException {

    private final ResultCode resultCode;

    public CustomException(ResultCode resultCode) {
        // 异常信息 = 错误代码 + 异常信息
        super("错误代码：" + resultCode.code() + " -- 错误信息：" + resultCode.message());
        this.resultCode = resultCode;
    }

    public CustomException(ResultCode resultCode, Throwable cause) {
        // 异常信息 = 错误代码 + 异常信息
        super("错误代码：" + resultCode.code() + " -- 错误信息：" + resultCode.message(), cause);
        this.resultCode = resultCode;
    }

}
