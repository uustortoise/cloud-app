package com.hotel.manage.user.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.util.StringUtil;
import com.hotel.api.user.UserControllerApi;
import com.hotel.common.constants.CommonConstants;
import com.hotel.common.utils.ValidateUtil;
import com.hotel.manage.user.entity.UserDetailsImpl;
import com.hotel.manage.user.service.DeviceGroupService;
import com.hotel.manage.user.service.UserDeviceGroupService;
import com.hotel.manage.user.service.UserService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.Min;
import java.util.*;

@Slf4j
@RestController
public class UserController implements UserControllerApi {

    @Autowired
    private UserService userService;
    @Autowired
    private UserDeviceGroupService userDeviceGroupService;
    @Autowired
    private DeviceGroupService deviceGroupService;
    @Autowired
    PasswordEncoder passwordEncoder;

    // 查询列表
    @Override
    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('user:list')")
    public ResponseResult<QueryResult<User>> list(@RequestParam("page") @Min(value = 1) Integer pageNum,
                                                  @RequestParam("size") @Min(value = 1) Integer size,
                                                  @RequestHeader(required = false) User data) {
        log.info(">>>>>> 入参[查询列表列表] :  user = {}", JSON.toJSONString(data));
        return userService.queryList(pageNum, size, data);

    }

    @Override
    @PostMapping("/users")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('user:add')")
    public ResponseResult<Object> add(@RequestBody User user) {
        log.info(">>>>>> 入参[添加用户] :  user = {}", JSON.toJSONString(user));

        if (StringUtil.isEmpty(user.getUsername()) || !ValidateUtil.passWord(user.getPassword())) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreateDate(new Date());

        return userService.addUser(user);
    }

    @Override
    @GetMapping("/users/{id}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('user:getById')")
    public ResponseResult<Object> getById(@PathVariable("id") Integer id) {
        log.info(">>>>>> 入参[获取用户信息] :  id = {}", JSON.toJSONString(id));
        User byId = userService.getById(id);
        if (byId == null) {
            return new ResponseResult<>(CommonCode.FAIL);
        }
        byId.setPassword("");
        return new ResponseResult<>(CommonCode.SUCCESS, byId);
    }

    @Override
    @PutMapping("/users/{id}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('user:update')")
    public ResponseResult<Object> update(HttpServletRequest request, @PathVariable("id") Integer id,
                                         @RequestBody User user) {
        log.info(">>>>>> 入参[更新用户信息] :  user = {}", JSON.toJSONString(user));

        // 用户名为空白字符时，忽略更新
        if (user.getUsername() != null && "".equals(user.getUsername().trim())) {
            user.setUsername(null);
        }
        // 密码为空白字符时，忽略更新
        if (user.getPassword() != null && "".equals(user.getPassword().trim())) {
            user.setPassword(null);
        }

        user.setId(id);
        if (!StringUtil.isEmpty(user.getPassword())) {
            if (!ValidateUtil.passWord(user.getPassword()))
                return new ResponseResult<>(CommonCode.INVALID_PARAM);
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        if (id == 1) {
            user.setPassword(null); //系统管理员不可以被禁用
            user.setState(1);
        }
        Integer userId = (Integer) request.getAttribute("userId");
        if (id.equals(userId)) {
            user.setState(null); //不可以修改自己的禁用状态
        }
        return userService.updateUser(user);
    }

    @Override
    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('user:delete')")
    public ResponseResult<Object> delete(HttpServletRequest request, @PathVariable("id") Integer id) {
        log.info(">>>>>> 入参[删除用户] :  id = {}", JSON.toJSONString(id));
        if (id == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        if (id == 1) {
            return new ResponseResult<>(CommonCode.ROLE_SYS);
        }
        Integer userId = (Integer) request.getAttribute("userId");
        if (id.equals(userId)) {
            return new ResponseResult<>(CommonCode.ROLE_SYS);//不可以删除自己
        }
        return userService.deleteUser(id);
    }

    @Override
    @PostMapping("/users/{id}/role/{roleId}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('user:bindRole')")
    public ResponseResult<Object> bindRole(@PathVariable("id") Integer id, @PathVariable("roleId") Integer roleId) {
        log.info(">>>>>> 入参[添加用户角色] :  userId = {}, roleId = {}", id, roleId);
        if (id == null || roleId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        if (roleId == 1) {
            return new ResponseResult<>(CommonCode.ROLE_SYS);
        }
        return userService.bindRole(id, roleId);
    }

    @Override
    @DeleteMapping("/users/{id}/role/{roleId}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('user:unBindRole')")
    public ResponseResult<Object> unBindRole(@PathVariable("id") Integer id, @PathVariable("roleId") Integer roleId) {
        log.info(">>>>>> 入参[删除用户角色] :  userId = {}, roleId = {}", id, roleId);
        if (id == null || roleId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        if (roleId == 1) {
            return new ResponseResult<>(CommonCode.ROLE_SYS);
        }
        return userService.unBindRoleByUserIdAndRoleId(id, roleId);
    }

    @Override
    @DeleteMapping("/user/{id}/cache")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('user:cache')")
    public ResponseResult<Object> refreshUser(HttpServletRequest request, @PathVariable("id") Integer id) {
        userService.removeUserNameById(id);
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    @DeleteMapping("/user/cache")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('user:cache')")
    public ResponseResult<Object> refreshUsers(HttpServletRequest request) {
        userService.removeAllUserCache();
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    @PutMapping("/user/{id}/pwd")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('user:resetPwd')")
    public ResponseResult<Object> resetPwd(HttpServletRequest request
            , @PathVariable("id") Integer id, @RequestBody Map<String, String> map) {
        log.info(">>>>>> 入参[重置用户密码] :  map = {}", JSON.toJSONString(map));
        String newPassword = map.get("newPassword");
        if (!ValidateUtil.passWord(newPassword))
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        if (id == 1) {
            return new ResponseResult<>(CommonCode.ROLE_SYS);
        }
        return userService.resetPwd(id, newPassword);
    }

    @Override
    @PutMapping("/user/pwd")
    public ResponseResult<Object> changerPwd(HttpServletRequest request
            , @RequestBody Map<String, String> map) {
        log.info(">>>>>> 入参[修改用户密码] :  map = {}", JSON.toJSONString(map));
        String oldPassword = map.get("oldPassword");
        String newPassword = map.get("newPassword");
        if (!StringUtils.hasLength(oldPassword)) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        if (!ValidateUtil.passWord(newPassword))
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        Integer userId = null;
        String token = null;
        try {
            userId = (Integer) request.getAttribute("userId");
            token = request.getHeader("token");
        } catch (Exception ignore) {
        }
        if (userId == null || token == null) {
            return new ResponseResult<>(CommonCode.NO_ACCESS);
        }
        return userService.changerPwd(token, userId, oldPassword, newPassword);
    }

    @Override
    @GetMapping("/user/info")
    public ResponseResult<Object> getUserInfo(HttpServletRequest request) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        log.info(">>>>>> 入参[获取登录用户信息] :  user = {}", userDetails);
        Map<String, Object> map = new HashMap<>();
        map.put("id", userDetails.getId());
        map.put("name", userDetails.getUsername());
        map.put("nickName", userDetails.getNickName());
        map.put("UHID", userDetails.getUHID());
        Collection<String> authorities = new ArrayList<>();
        List<Role> roles = userDetails.getRoles();
        if (roles != null) {
            for (Role role : roles) {
                if (role != null && StringUtils.hasLength(role.getKeyword())) {
                    authorities.add("ROLE_" + role.getKeyword());
                }
            }
        }
        List<Permit> permits = userDetails.getPermits();
        if (permits != null) {
            for (Permit permit : permits) {
                if (permit != null && StringUtils.hasLength(permit.getKeyword())) {
                    authorities.add(permit.getKeyword());
                }
            }
        }
        map.put("roles", authorities);
        return new ResponseResult<>(CommonCode.SUCCESS, map);
    }

    @Override
    @GetMapping("user/{userId}/role")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('user:getRole','user:updateRole')")
    public ResponseResult<Object> getUserRole(@PathVariable("userId") Integer userId) {
        log.info(">>>>>> 入参[查看用户角色] :  userId = {}", JSON.toJSONString(userId));
        if (userId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return userService.getUserRole(userId);
    }

    @Override
    @GetMapping("/user/{userId}/permit")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('user:getPermit')")
    public ResponseResult<Object> getUserPermit(@PathVariable("userId") Integer userId) {
        log.info(">>>>>> 入参[查看用户权限] :  userId = {}", JSON.toJSONString(userId));
        return userService.getUserPermit(userId);
    }

    @Override
    @PutMapping("/users/{id}/roles")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('user:updateRole')")
    public ResponseResult<Object> updateRoles(@PathVariable("id") Integer userId, @RequestBody com.hotel.model.user.User user) {
        log.info(">>>>>> 入参[更新用户角色] :  userId = {}, roleIds = {}", userId, user.getRoleIds());
        if (userId == null || user.getRoleIds() == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        if (userId == 1) {
            return new ResponseResult<>(CommonCode.ROLE_SYS);
        }
        return userService.updateRoles(userId, user.getRoleIds());
    }

    @Override
    @PutMapping("/users/{id}/hotels")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('user:updateHotel')")
    public ResponseResult<Object> updateHotels(@PathVariable("id") Integer userId, @RequestBody String info) {
        log.info(">>>>>> 入参[更新用户酒店信息] :  userId = {}, hotels = {}", userId, info);
        if (userId == null || !StringUtils.hasLength(info)) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        JSONArray array;
        try {
            array = JSONObject.parseArray(info);
        } catch (Exception e) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }

        List<UserHotel> list = new ArrayList<>();
        try {
            for (int i = 0; i < array.size(); i++) {
                JSONObject jsonObject = array.getJSONObject(i);
                String hotelId = jsonObject.getString("_id");
                String hotelName = jsonObject.getString("name");
                UserHotel userHotel = new UserHotel();
                userHotel.setUserId(userId);
                userHotel.setHotelId(hotelId);
                userHotel.setHotelName(hotelName);
                userHotel.setHotelInfo(jsonObject.toJSONString());
                list.add(userHotel);
            }
        } catch (Exception e) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return userService.updateUserHotels(userId, list);
    }

    @Override
    @PutMapping("/userInfo")
    public ResponseResult<Object> updateUserInfo(HttpServletRequest request, @RequestBody Map<String, String> map) {
        log.info(">>>>>> 入参[更新用户信息] :  map = {}", JSON.toJSONString(map));
        String deviceToken = map.get("deviceToken");
        String channel = (String) request.getAttribute("channel");
        Integer userId = (Integer) request.getAttribute("userId");
        if (!StringUtils.hasLength(deviceToken) || !StringUtils.hasLength(channel) || userId == null)
            return new ResponseResult<>(CommonCode.SUCCESS);
        UserInfo userInfo = new UserInfo();
        try {
            userInfo.setDeviceType(Integer.parseInt(channel));
        } catch (Exception ignore) {
            userInfo.setDeviceType(Integer.parseInt(CommonConstants.CHANNEL_DEFAULT));
        }
        userInfo.setUserId(userId);
        userInfo.setDeviceToken(deviceToken);
        userService.updateUserInfo(userInfo, false);
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    @GetMapping("/users/{id}/hotels")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('user:updateHotel')")
    public ResponseResult<Object> getHotels(@PathVariable("id") Integer userId) {
        log.info(">>>>>> 入参[获取用户酒店信息] :  userId = {}", userId);
        if (userId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return userService.getUserHotels(userId);
    }

    @Override
    @GetMapping("/hotel/{id}/users")
    public ResponseResult<Object> getHotelUsers(HttpServletRequest request, @PathVariable("id") String hotelId) {
        Integer userId = (Integer) request.getAttribute("userId");
        log.info(">>>>>> 入参[获取酒店用户信息] :  userId = {}", userId);
        if (userId == null || !StringUtils.hasLength(hotelId)) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return userService.getHotelUsers(hotelId);
    }

    @Override
    @GetMapping("/hotels")
    public ResponseResult<Object> getHotels(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        log.info(">>>>>> 入参[获取酒店信息] :  userId = {}", userId);
        if (userId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return userService.getUserHotels(userId);
    }

    @Override
    @PutMapping("/users/{userId}/deviceGroup/{groupId}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('user:updateDeviceGroup')")
    public ResponseResult<Object> addDeviceGroup(@PathVariable("userId") Integer userId, @PathVariable("groupId") Integer groupId) {
        log.info(">>>>>> 入参[用户添加设备分组] :  userId = {}， groupId = {}", userId, groupId);
        if (userId == null || groupId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        DeviceGroup deviceGroup = deviceGroupService.getById(groupId);
        if (deviceGroup == null)
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        UserDeviceGroup userDeviceGroup = userDeviceGroupService.selectByUserId(userId);
        if (userDeviceGroup == null) {
            userDeviceGroup = new UserDeviceGroup();
        }
        if (groupId.equals(userDeviceGroup.getGroupId())) {
            return new ResponseResult<>(CommonCode.SUCCESS);
        }
        userDeviceGroup.setUserId(userId);
        userDeviceGroup.setGroupId(groupId);
        if (userDeviceGroupService.saveOrUpdate(userDeviceGroup)) {
            userService.removeUserNameById(userId);
            return new ResponseResult<>(CommonCode.SUCCESS);
        } else
            return new ResponseResult<>(CommonCode.FAIL);
    }

}
