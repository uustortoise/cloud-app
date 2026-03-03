package com.hotel.manage.user.controller;

import com.alibaba.fastjson.JSON;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.common.utils.ValidateUtil;
import com.hotel.api.user.RoleControllerApi;
import com.hotel.model.user.Role;
import com.hotel.model.user.RolePermit;
import com.hotel.model.user.RoleInfo;
import com.hotel.manage.user.service.RoleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Min;

@Slf4j
@RestController
public class RoleController implements RoleControllerApi {

    @Autowired
    private RoleService roleService;

    // 查询列表
    @Override
    @GetMapping("/role")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('role:list','user:updateRole')")
    public ResponseResult<QueryResult<Role>> list(@RequestParam(value = "page", required = false) @Min(value = 1) Integer pageNum,
                                                  @RequestParam(value = "size", required = false) @Min(value = 1) Integer size,
                                                  @RequestHeader(required = false) Role data) {
        log.info(">>>>>> 入参[角色列表] :  role = {}", JSON.toJSONString(data));
        return roleService.queryList(pageNum, size, data);

    }

    @Override
    @PostMapping("/role")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('role:add')")
    public ResponseResult<Object> add(@RequestBody Role role) {
        log.info(">>>>>> 入参[角色添加] :  role = {}", JSON.toJSONString(role));
        if (role == null || role.getKeyword() == null || role.getRoleName() == null
                || !StringUtils.hasLength(role.getRoleName().trim())
                || !StringUtils.hasLength(role.getKeyword().trim())
                || !ValidateUtil.roleKey(role.getKeyword().trim())) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return roleService.addRole(role);
    }

    @Override
    @GetMapping("/role/{id}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('role:getById')")
    public ResponseResult<Object> getById(@PathVariable("id") Integer id) {
        log.info(">>>>>> 入参[角色查询] :  id = {}", JSON.toJSONString(id));
        if (id == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        Role role = roleService.getById(id);
        if (role == null) {
            return new ResponseResult<>(CommonCode.USER_UN_EXISTED);
        }
        return new ResponseResult<>(CommonCode.SUCCESS, role);
    }

    @Override
    @PutMapping("/role/{id}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('role:update')")
    public ResponseResult<Object> update(@PathVariable("id") Integer id,
                                         @RequestHeader Role role) {
        log.info(">>>>>> 入参 :  role = {}", JSON.toJSONString(role));
        role.setId(id);
        if (role.getKeyword() != null && !StringUtils.hasLength(role.getKeyword().trim())) {
            role.setKeyword(null);
        }
        if (id == 1 || id == 2) {
            role.setRoleName(null);
            role.setKeyword(null);//内置角色关键字不能修改
        }
        if (StringUtils.hasLength(role.getKeyword()) && !ValidateUtil.roleKey(role.getKeyword().trim())) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return roleService.updateRole(role);
    }

    @Override
    @DeleteMapping("/role/{id}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('role:delete')")
    public ResponseResult<Object> delete(@PathVariable("id") Integer id) {
        log.info(">>>>>> 入参 :  id = {}", JSON.toJSONString(id));
        if (id == 1 || id == 2) {  //内置角色不能被删除
            return new ResponseResult<>(CommonCode.ROLE_BEING_USED);
        }
        return roleService.deleteRole(id);
    }

    @Override
    @PostMapping("/role/{roleId}/permits")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('role:bindPermits')")
    public ResponseResult<Object> bindPermits(@RequestBody RolePermit roelPermit) {
        log.info(">>>>>> 入参[角色批量绑定权限] :  roelPermit = {}", JSON.toJSONString(roelPermit));
        if (roelPermit.getRoleId() == null || roelPermit.getPermitIds() == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        if (roelPermit.getRoleId() == 1) {
            return new ResponseResult<>(CommonCode.SUCCESS);
        }
        return roleService.bindPermits(roelPermit.getRoleId(), roelPermit.getPermitIds());
    }

    @Override
    @PostMapping("/role/{roleId}/permit/{permitId}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('role:bindPermit')")
    public ResponseResult<Object> bindPermit(@PathVariable("roleId") Integer roleId
            , @PathVariable("permitId") Integer permitId) {
        log.info(">>>>>> 入参[角色绑定权限] :  roleId = {}，permitId = {}", roleId, permitId);
        if (roleId == null || permitId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        if (roleId == 1) {
            return new ResponseResult<>(CommonCode.SUCCESS);
        }
        return roleService.bindPermit(roleId, permitId);
    }

    @Override
    @DeleteMapping("/role/{roleId}/permit/{permitId}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('role:unBindPermit')")
    public ResponseResult<Object> unBindPermit(@PathVariable("roleId") Integer roleId
            , @PathVariable("permitId") Integer permitId) {
        log.info(">>>>>> 入参[角色解绑权限] :  roleId = {}，permitId = {}", roleId, permitId);
        if (roleId == null || permitId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return roleService.unBindRoleByRoleIdAndPermitId(roleId, permitId);
    }

    @Override
    @PostMapping("/role/info")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('role:addInfo')")
    public ResponseResult<Object> addRoleInfo(@RequestBody RoleInfo roleInfo) {
        log.info(">>>>>> 入参[角色信息添加] :  roleInfo = {}", roleInfo);
        if (roleInfo == null || roleInfo.getRoleName() == null
                || roleInfo.getKeyword() == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return roleService.addRoleInfo(roleInfo);
    }

    @Override
    @PutMapping("/role/info")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('role:updateInfo')")
    public ResponseResult<Object> updateRoleInfo(@RequestBody RoleInfo roleInfo) {
        log.info(">>>>>> 入参[角色信息更新] :  roleInfo = {}", roleInfo);
        if (roleInfo == null || roleInfo.getId() == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        if (roleInfo.getId() == 1) {
            return new ResponseResult<>(CommonCode.SUCCESS);
        }
        return roleService.updateRoleInfo(roleInfo);
    }

}
