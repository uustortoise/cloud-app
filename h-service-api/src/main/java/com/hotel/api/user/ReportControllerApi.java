package com.hotel.api.user;

import com.hotel.model.response.result.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Date;

@Api(tags = "分析报告相关接口")
public interface ReportControllerApi {

    @ApiOperation("获取设备组报告信息")
    ResponseResult<Object> getReports(@PathVariable("groupId") Integer groupId, @PathVariable("date") @DateTimeFormat(pattern = "yyyy-MM-dd") Date date);

    @ApiOperation("获取MoldRisk信息")
    ResponseResult<Object> getMoldRisk(@PathVariable("groupId") Integer groupId, @PathVariable(value = "date", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd-HH") Date date);

}
