package com.hotel.manage.user.service;

import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Role;
import com.hotel.model.user.RoleInfo;

import java.util.List;

public interface RoleService {
    Role getById(Integer id);

    ResponseResult<QueryResult<Role>> queryList(Integer pageNum, Integer size, Role role);

    ResponseResult<Object> addRole(Role role);

    ResponseResult<Object> updateRole(Role role);

    ResponseResult<Object> deleteRole(Integer roleId);

    ResponseResult<Object> bindPermits(Integer roleId, List<Integer> permitIds);

    ResponseResult<Object> bindPermit(Integer roleId, Integer permitId);

    ResponseResult<Object> unBindPermit(Integer rolePermitId);

    ResponseResult<Object> unBindRoleByRoleIdAndPermitId(Integer roleId, Integer permitId);

    ResponseResult<Object> addRoleInfo(RoleInfo roleInfo);

    ResponseResult<Object> updateRoleInfo(RoleInfo roleInfo);

}
