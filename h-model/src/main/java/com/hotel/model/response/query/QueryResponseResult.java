package com.hotel.model.response.query;

import com.hotel.model.response.code.ResultCode;
import com.hotel.model.response.result.ResponseResult;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
@ToString
@NoArgsConstructor
public class QueryResponseResult<T> extends ResponseResult<Object> implements Serializable {

    @ApiModelProperty("查询结果")
    QueryResult<T> queryResult;

    public QueryResponseResult(ResultCode resultCode, QueryResult<T> queryResult) {
        super(resultCode);
        this.queryResult = queryResult;
    }
}
