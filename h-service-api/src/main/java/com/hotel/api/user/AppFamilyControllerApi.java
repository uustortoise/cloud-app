package com.hotel.api.user;

import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupVital;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jetbrains.annotations.Range;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.Min;
import java.util.Date;

@Api(tags = "AppFamily接口")
public interface AppFamilyControllerApi {
    @ApiOperation("获取首页数据")
    ResponseResult<Object> getHomeData(@RequestAttribute("userId") Integer userId, @RequestAttribute("channel") String channel, @RequestAttribute("deviceGroupId") Integer deviceGroupId);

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
            , @RequestAttribute("deviceGroupId") Integer deviceGroupId
            , @PathVariable(value = "date") Date date
            , @PathVariable(value = "count") @Range(to = 1, from = 365) int count);

    @ApiOperation("获取ICOPE分组平均数据")
    ResponseResult<Object> getICOPEDataGroup(@RequestAttribute("userId") Integer userId
            , @RequestAttribute("deviceGroupId") Integer deviceGroupId
            , @PathVariable(value = "starDate") Date startDate
            , @PathVariable(value = "endDate") Date endDate
            , @PathVariable(value = "step") @Range(to = 30, from = 365) int step);

    @ApiOperation("获取adl数据")
    ResponseResult<Object> getADLData(@RequestAttribute("userId") Integer userId
            , @RequestAttribute("deviceGroupId") Integer deviceGroupId
            , @PathVariable(value = "date") Date date
            , @PathVariable(value = "count") @Range(to = 1, from = 365) int count);

    @ApiOperation("获取知识库列表")
    ResponseResult<Object> getKnowledge(@RequestAttribute("userId") Integer userId);

    @ApiOperation("获取知识内容")
    ResponseResult<Object> getKnowledgeInfo(@RequestAttribute("userId") Integer userId, @PathVariable("id") Integer id);

    @ApiOperation("获取通知列表数据")
    ResponseResult<Object> getNotifyList(@RequestAttribute("userId") Integer userId
            , @RequestAttribute("deviceGroupId") Integer deviceGroupId
            , @RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1) Integer pageNum
            , @RequestParam(value = "size", required = false, defaultValue = "15") @Min(value = -1) Integer size
            , @PathVariable(value = "level") Integer level);

    @ApiOperation("更新生命体征")
    ResponseResult<Object> updateGroupVital(HttpServletRequest request, @RequestAttribute("userId") Integer userId, @RequestAttribute("channel") String channel, @RequestAttribute("deviceGroupId") Integer deviceGroupId, @RequestBody GroupVital vital);

    @ApiOperation("获取生命体征")
    ResponseResult<Object> getGroupVital(@RequestAttribute("userId") Integer userId, @RequestAttribute("channel") String channel, @RequestAttribute("deviceGroupId") Integer deviceGroupId);

}
