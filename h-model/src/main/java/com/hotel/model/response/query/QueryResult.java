package com.hotel.model.response.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 通用的查询结果响应体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class QueryResult<T> implements Serializable {

    @ApiModelProperty("数据列表")
    private List<T> dataList;

    @ApiModelProperty("数据总数")
    private long total;
}
