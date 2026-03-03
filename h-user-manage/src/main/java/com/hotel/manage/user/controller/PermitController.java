package com.hotel.manage.user.controller;

import com.alibaba.fastjson.JSON;
import com.hotel.api.user.PermitControllerApi;
import com.hotel.manage.user.service.PermitService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Permit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Min;

@Slf4j
@RestController
public class PermitController implements PermitControllerApi {

    @Autowired
    private PermitService permitService;

    // 查询列表
    @Override
    @GetMapping("/permit")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('permit:list','role:list')")
    public ResponseResult<QueryResult<Permit>> list(@RequestParam(value = "page", required = false) @Min(value = 1) Integer pageNum,
                                                    @RequestParam(value = "size", required = false) @Min(value = 1) Integer size,
                                                    @RequestHeader(required = false) Permit permit) {
        log.info(">>>>>> 入参[权限列表] :  permit = {}", JSON.toJSONString(permit));
        return permitService.queryList(pageNum, size, permit);
    }

    @Override
    @PostMapping("/permit")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('permit:add')")
    public ResponseResult<Object> add(@RequestBody Permit permit) {
        log.info(">>>>>> 入参[权限添加] :  permit = {}", JSON.toJSONString(permit));
        if (permit.getKeyword() == null || !StringUtils.hasLength(permit.getKeyword().trim())
                || permit.getKeyword().trim().toUpperCase().startsWith("ROLE_"))
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        return permitService.addPermit(permit);
    }

    @Override
    @GetMapping("/permit/{id}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('permit:getById')")
    public ResponseResult<Object> getById(@PathVariable("id") Integer id) {
        log.info(">>>>>> 入参[权限查看] :  id = {}", JSON.toJSONString(id));
        Permit byId = permitService.getById(id);
        if (byId == null) {
            return new ResponseResult<>(CommonCode.DATE_NOT_EXIST);
        }
        return new ResponseResult<>(CommonCode.SUCCESS, 1);
    }

    @Override
    @PutMapping("/permit/{id}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('permit:update')")
    public ResponseResult<Object> update(@PathVariable("id") Integer id,
                                         @RequestBody Permit permit) {
        log.info(">>>>>> 入参[权限更新] :  permit = {}", JSON.toJSONString(permit));
        permit.setId(id);
        if (permit.getKeyword() == null || !StringUtils.hasLength(permit.getKeyword().trim())
                || permit.getKeyword().trim().toUpperCase().startsWith("ROLE_")) {
            permit.setKeyword(null);
        }
        return permitService.updatePermit(permit);
    }

    @Override
    @DeleteMapping("/permit/{id}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('permit:delete')")
    public ResponseResult<Object> delete(@PathVariable("id") Integer id) {
        log.info(">>>>>> 入参[权限删除] :  id = {}", JSON.toJSONString(id));
        return permitService.deletePermit(id);
    }

    @Override
    @GetMapping("/role/{roleId}/permit")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('permit:getByRoleId','role:updateInfo')")
    public ResponseResult<Object> getByRoleId(@PathVariable("roleId") Integer roleId) {
        log.info(">>>>>> 入参[查看角色权限] :  roleId = {}", JSON.toJSONString(roleId));
        return permitService.getByRoleId(roleId);
    }

}
