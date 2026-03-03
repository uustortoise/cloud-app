package com.hotel.manage.user.service;

import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Permit;

public interface PermitService {
    Permit getById(Integer id);

    ResponseResult<QueryResult<Permit>> queryList(Integer pageNum, Integer size, Permit permit);

    ResponseResult<Object> addPermit(Permit permit);

    ResponseResult<Object> updatePermit(Permit permit);

    ResponseResult<Object> deletePermit(Integer permitId);

    ResponseResult<Object> getByRoleId(Integer roleId);

}
