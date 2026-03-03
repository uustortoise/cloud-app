package com.hotel.api.user;

import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Permit;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.constraints.Min;

@Api(tags = "权限管理相关接口")
public interface PermitControllerApi {

    @ApiOperation("查询列表")
    ResponseResult<QueryResult<Permit>> list(@RequestParam("page") @Min(value = 1) Integer pageNum,
                                             @RequestParam("size") @Min(value = 1) Integer size,
                                             @RequestHeader Permit permit);

    @ApiOperation("新增权限")
    ResponseResult<Object> add(@RequestBody Permit permit);

    @ApiOperation("通过id查权限")
    ResponseResult<Object> getById(@PathVariable("id") Integer id);

    @ApiOperation("更新权限")
    ResponseResult<Object> update(@PathVariable("id") Integer id,
                                  @RequestBody Permit permit);

    @ApiOperation("删除权限")
    ResponseResult<Object> delete(@PathVariable("id") Integer id);

    @ApiOperation("通过roleId查权限列表")
    ResponseResult<Object> getByRoleId(@PathVariable("roleId") Integer roleId);
}
