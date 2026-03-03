package com.hotel.api.user;

import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Min;

@Api(tags = "设备管理服务")
public interface DeviceControllerApi {

    @ApiOperation("查询分组列表")
    ResponseResult<QueryResult<DeviceGroup>> listDeviceGroup(@RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1) Integer pageNum,
                                                             @RequestParam(value = "size", required = false, defaultValue = "10") @Min(value = -1) Integer size,
                                                             @RequestHeader(required = false) DeviceGroup data);

    @ApiOperation("查询设备列表")
    ResponseResult<QueryResult<Device>> listDevice(@RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1) Integer pageNum,
                                                   @RequestParam(value = "size", required = false, defaultValue = "10") @Min(value = -1) Integer size,
                                                   @RequestHeader(required = false) Device data);

    @ApiOperation("新增分组")
    ResponseResult<Object> addDeviceGroup(@RequestBody DeviceGroup deviceGroup);

    @ApiOperation("更新分组")
    ResponseResult<Object> updateDeviceGroup(@PathVariable("id") Integer id,
                                             @RequestBody DeviceGroup deviceGroup);

    @ApiOperation("删除分组")
    ResponseResult<Object> deleteDeviceGroup(@PathVariable("id") Integer id);

    @ApiOperation("获取分组信息")
    ResponseResult<Object> getDeviceGroup(@PathVariable("id") Integer id);

    @ApiOperation("更新分组信息")
    ResponseResult<Object> updateDeviceGroup(@PathVariable("id") Integer id, @RequestBody DeviceGroupInfo deviceGroupInfo);

}
