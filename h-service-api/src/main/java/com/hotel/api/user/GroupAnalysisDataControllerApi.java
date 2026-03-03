package com.hotel.api.user;

import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.Min;
import java.util.Date;

@Api(tags = "分析数据查询服务")
public interface GroupAnalysisDataControllerApi {

    @ApiOperation("查询列表")
    ResponseResult<QueryResult<GroupEventData>> listGroupEventData(@RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1) Integer pageNum,
                                                                   @RequestParam(value = "size", required = false, defaultValue = "10") @Min(value = -1) Integer size,
                                                                   @RequestHeader(required = false) GroupDataSearch data);

    @ApiOperation("查询日报事件")
    ResponseResult<QueryResult<GroupEvent>> listGroupEvent(@RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1) Integer pageNum,
                                                           @RequestParam(value = "size", required = false, defaultValue = "10") @Min(value = -1) Integer size,
                                                           @RequestHeader(required = false) GroupDataSearch data);

    @ApiOperation("查询日报事件状态")
    ResponseResult<QueryResult<GroupEventStatus>> listGroupEventStatus(@RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1) Integer pageNum,
                                                           @RequestParam(value = "size", required = false, defaultValue = "10") @Min(value = -1) Integer size,
                                                           @RequestHeader(required = false) GroupDataSearch data);

    @ApiOperation("查询日报列表")
    ResponseResult<QueryResult<GroupDayReport>> listGroupDayReport(@RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1) Integer pageNum,
                                                                   @RequestParam(value = "size", required = false, defaultValue = "10") @Min(value = -1) Integer size,
                                                                   @RequestHeader(required = false) GroupDataSearch data);

    @ApiOperation("查询周报列表")
    ResponseResult<QueryResult<GroupWeeklyReport>> listGroupWeeklyReport(@RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1) Integer pageNum,
                                                                         @RequestParam(value = "size", required = false, defaultValue = "10") @Min(value = -1) Integer size,
                                                                         @RequestHeader(required = false) GroupDataSearch data);

    @ApiOperation("查询月报列表")
    ResponseResult<QueryResult<GroupMonthlyReport>> listGroupMonthlyReport(@RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1) Integer pageNum,
                                                                           @RequestParam(value = "size", required = false, defaultValue = "10") @Min(value = -1) Integer size,
                                                                           @RequestHeader(required = false) GroupDataSearch data);

    @ApiOperation("查询报告文案列表")
    ResponseResult<QueryResult<GroupReportContent>> listGroupDayReportContent(@RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1) Integer pageNum,
                                                                              @RequestParam(value = "size", required = false, defaultValue = "10") @Min(value = -1) Integer size,
                                                                              @RequestHeader(required = false) GroupDataSearch data);

    @ApiOperation("重新计算日报")
    ResponseResult<Object> resetGroupDayReport(@PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime,
                                               @RequestParam(required = false) Integer groupId,
                                               @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime);

    @ApiOperation("添加日报文案")
    ResponseResult<Object> updateGroupReportContent(HttpServletRequest request, @RequestBody GroupReportContent survey);

}
