package com.hotel.api.user;

import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.result.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.constraints.Min;
import java.util.Date;

@Api(tags = "新版AppV2接口")
public interface AppV2ControllerApi {
    @ApiOperation("获取首页数据")
    ResponseResult<Object> getHomeData(@RequestAttribute("userId") Integer userId, @RequestAttribute("deviceGroupId") Integer deviceGroupId);

    @ApiOperation("获取Report数据")
    ResponseResult<Object> getEnvironmentData(@RequestAttribute("userId") Integer userId
            , @RequestAttribute("deviceGroupId") Integer deviceGroupId, Date date
            , @RequestParam(value = "minutes", required = false) Integer minutes);

    @ApiOperation("获取Report数据")
    ResponseResult<Object> getReportContent(@RequestAttribute("userId") Integer userId
            , @RequestAttribute("deviceGroupId") Integer deviceGroupId
            , @PathVariable("date") Date date
            , @PathVariable("type") Integer type);

    @ApiOperation("获取ICOPE数据")
    ResponseResult<Object> getICOPEData(@RequestAttribute("userId") Integer userId
            , @RequestAttribute("deviceGroupId") Integer deviceGroupId);


    @ApiOperation("获取adl数据")
    ResponseResult<Object> getADLData(@RequestAttribute("userId") Integer userId
            , @RequestAttribute("deviceGroupId") Integer deviceGroupId
            , @RequestParam(value = "size", required = false, defaultValue = "15") @Min(value = 1) int size);

    @ApiOperation("获取知识库列表")
    ResponseResult<Object> getKnowledge(@RequestAttribute("userId") Integer userId);

    @ApiOperation("获取知识内容")
    ResponseResult<Object> getKnowledgeInfo(@RequestAttribute("userId") Integer userId, @PathVariable("id") Integer id);

    @ApiOperation("获取通知列表数据")
    ResponseResult<Object> getNotifyList(@RequestAttribute("userId") Integer userId
            , @RequestAttribute("deviceGroupId") Integer deviceGroupId
            , @RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1) Integer pageNum
            , @RequestParam(value = "size", required = false, defaultValue = "15") @Min(value = -1) Integer size
            , @RequestHeader(required = false) GroupDataSearch data);

}
