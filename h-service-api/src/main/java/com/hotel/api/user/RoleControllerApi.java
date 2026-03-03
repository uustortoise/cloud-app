package com.hotel.api.user;

import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Role;
import com.hotel.model.user.RoleInfo;
import com.hotel.model.user.RolePermit;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.constraints.Min;

@Api(tags = "角色管理相关接口")
public interface RoleControllerApi {

    @ApiOperation("查询列表")
    ResponseResult<QueryResult<Role>> list(@RequestParam("page") @Min(value = 1) Integer pageNum,
                                           @RequestParam("size") @Min(value = 1) Integer size,
                                           @RequestHeader(required = false) Role data);

    @ApiOperation("新增角色")
    ResponseResult<Object> add(@RequestBody Role role);

    @ApiOperation("通过id查角色")
    ResponseResult<Object> getById(@PathVariable("id") Integer id);

    @ApiOperation("更新角色")
    ResponseResult<Object> update(@PathVariable("id") Integer id,
                                  @RequestBody Role role);

    @ApiOperation("删除角色")
    ResponseResult<Object> delete(@PathVariable("id") Integer id);

    @ApiOperation("批量绑定权限")
    ResponseResult<Object> bindPermits(@RequestBody RolePermit roelPermit);

    @ApiOperation("绑定权限")
    ResponseResult<Object> bindPermit(@PathVariable("roleId") Integer roleId
            , @PathVariable("permitId") Integer permitId);

    @ApiOperation("解绑权限")
    ResponseResult<Object> unBindPermit(@PathVariable("roleId") Integer roleId
            , @PathVariable("permitId") Integer permitId);

    @ApiOperation("添加角色信息")
    ResponseResult<Object> addRoleInfo(@RequestBody RoleInfo roleInfo);

    @ApiOperation("更新角色信息")
    ResponseResult<Object> updateRoleInfo(@RequestBody RoleInfo roleInfo);
}
