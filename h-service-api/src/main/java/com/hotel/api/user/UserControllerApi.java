package com.hotel.api.user;

import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.User;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.Min;
import java.util.Map;

@Api(tags = "用户管理相关接口")
public interface UserControllerApi {

    @ApiOperation("查询列表")
    ResponseResult<QueryResult<User>> list(@RequestParam("page") @Min(value = 1) Integer pageNum,
                                           @RequestParam("size") @Min(value = 1) Integer size,
                                           @RequestHeader(required = false) User data);

    @ApiOperation("新增用户")
    ResponseResult<Object> add(@RequestBody User data);

    @ApiOperation("通过id查用户")
    ResponseResult<Object> getById(@PathVariable("id") Integer id);

    @ApiOperation("更新用户")
    ResponseResult<Object> update(HttpServletRequest request, @PathVariable("id") Integer id,
                                  @RequestBody User data);

    @ApiOperation("删除用户")
    ResponseResult<Object> delete(HttpServletRequest request, @PathVariable("id") Integer id);

    @ApiOperation("绑定角色")
    ResponseResult<Object> bindRole(@PathVariable("id") Integer id, @PathVariable("roleId") Integer roleId);

    @ApiOperation("解绑角色")
    ResponseResult<Object> unBindRole(@PathVariable("id") Integer id, @PathVariable("roleId") Integer roleId);

    @ApiOperation("重置密码")
    ResponseResult<Object> changerPwd(HttpServletRequest request, @RequestBody Map<String, String> map);

    @ApiOperation("获取登录用户信息")
    ResponseResult<Object> getUserInfo(HttpServletRequest request);

    @ApiOperation("重置密码")
    ResponseResult<Object> resetPwd(HttpServletRequest request
            , @PathVariable("id") Integer id, @RequestBody Map<String, String> map);

    @ApiOperation("刷新用户缓存")
    ResponseResult<Object> refreshUser(HttpServletRequest request
            , @PathVariable("id") Integer id);

    @ApiOperation("刷新所有用户缓存")
    ResponseResult<Object> refreshUsers(HttpServletRequest request);

    @ApiOperation("查询用户角色")
    ResponseResult<Object> getUserRole(@PathVariable("userId") Integer userId);

    @ApiOperation("查询用户权限")
    ResponseResult<Object> getUserPermit(@PathVariable("userId") Integer userId);

    @ApiOperation("绑定角色")
    ResponseResult<Object> updateRoles(@PathVariable("userId") Integer userId, @RequestBody User user);

    @ApiOperation("更新酒店信息")
    ResponseResult<Object> updateHotels(@PathVariable("userId") Integer userId, @RequestBody String hotels);

    @ApiOperation("更新用户信息")
    ResponseResult<Object> updateUserInfo(HttpServletRequest request, @RequestBody Map<String, String> map);

    @ApiOperation("获取酒店信息")
    ResponseResult<Object> getHotels(@PathVariable("userId") Integer userId);

    @ApiOperation("获取酒店用户信息")
    ResponseResult<Object> getHotelUsers(HttpServletRequest request, @PathVariable("hotelId") String hotelId);

    @ApiOperation("获取酒店信息")
    ResponseResult<Object> getHotels(HttpServletRequest request);

    @ApiOperation("用户添加设备分组")
    ResponseResult<Object> addDeviceGroup(@PathVariable("userId") Integer userId, @PathVariable("groupId") Integer groupId);
}
