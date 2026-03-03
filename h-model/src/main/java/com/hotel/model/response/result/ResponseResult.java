package com.hotel.model.response.result;

import com.hotel.model.response.code.ResultCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 通用的响应结果集-->顶级父类
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "全局通用返回结果")
public class ResponseResult<T> implements Serializable {

    @ApiModelProperty("操作是否成功")
    private boolean success;
    @ApiModelProperty("操作状态码")
    private int code;
    @ApiModelProperty("提示信息")
    private String message;
    @ApiModelProperty("返回结果数据")
    private T data;

    public ResponseResult(ResultCode resultCode) {
        this.success = resultCode.success();
        this.code = resultCode.code();
        this.message = resultCode.message();
    }

    public ResponseResult(ResultCode resultCode, T data) {
        this.success = resultCode.success();
        this.code = resultCode.code();
        this.message = resultCode.message();
        this.data = data;
    }
}
