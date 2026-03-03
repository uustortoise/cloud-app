package com.hotel.manage.user.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.common.exception.ExceptionCast;
import com.hotel.manage.user.dao.mapper.PermitMapper;
import com.hotel.manage.user.dao.mapper.RolePermitMapper;
import com.hotel.manage.user.dao.mapper.UserMapper;
import com.hotel.manage.user.service.PermitService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Permit;
import com.hotel.model.user.RolePermit;
import com.hotel.model.user.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.cache.SpringCacheBasedUserCache;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class PermitServiceImpl implements PermitService {
    @Resource
    UserMapper userMapper;
    @Resource
    PermitMapper permitMapper;
    @Resource
    RolePermitMapper rolePermitMapper;
    @Autowired
    SpringCacheBasedUserCache userCache;

    @Override
    public Permit getById(Integer id) {
        return permitMapper.selectByPrimaryKey(id);
    }

    // 查询权限列表
    @Override
    public ResponseResult<QueryResult<Permit>> queryList(Integer pageNum, Integer size, Permit permit) {
        QueryResult<Permit> queryResult = new QueryResult<>();
        if (pageNum == null || size == null) {
            List<Permit> list = permitMapper.selectByCondition(permit);
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<Permit> page = PageHelper.startPage(pageNum, size)) {
                List<Permit> list = permitMapper.selectByCondition(permit);
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @Override
    public ResponseResult<Object> addPermit(Permit permit) {
        List<Permit> permits = permitMapper.selectByKeyword(permit.getKeyword());
        if (permits.size() > 0) {
            return new ResponseResult<>(CommonCode.PERMIT_REPEAT);
        }
        permit.setCreateDate(new Date());
        int i = permitMapper.insertSelective(permit);
        if (i != 1) {
            ExceptionCast.cast(CommonCode.FAIL);
        }
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    public ResponseResult<Object> updatePermit(Permit permit) {
        if (permit.getKeyword() != null) {
            Permit oldPermit = permitMapper.selectByPrimaryKey(permit.getId());
            if (oldPermit == null) {
                return new ResponseResult<>(CommonCode.PERMIT_REPEAT);
            }
            if (!permit.getKeyword().equals(oldPermit.getKeyword())) {
                List<Permit> permits = permitMapper.selectByKeyword(permit.getKeyword());
                if (permits.size() > 0) {
                    return new ResponseResult<>(CommonCode.PERMIT_REPEAT);
                }
            }
        }
        int i = permitMapper.updateSelective(permit);
        if (i == 1) {
            updateUserCache(permit.getId());
        } else {
            ExceptionCast.cast(CommonCode.FAIL);
        }
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    public ResponseResult<Object> deletePermit(Integer permitId) {
        List<RolePermit> rolePermits = rolePermitMapper.selectByPermitId(permitId);
        if (rolePermits.size() > 0) {
            return new ResponseResult<>(CommonCode.PERMIT_BEING_USED);
        }
        int i = permitMapper.deleteById(permitId);
        if (i != 1) {
            ExceptionCast.cast(CommonCode.FAIL);
        }
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    public ResponseResult<Object> getByRoleId(Integer roleId) {
        List<Permit> rolePermits = permitMapper.getByRoleId(roleId);
        return new ResponseResult<>(CommonCode.SUCCESS, rolePermits);
    }

    private void updateUserCache(Integer permitId) {
        if (userCache == null || permitId == null)
            return;
        List<User> users = userMapper.selectByPermitId(permitId);
        if (users != null) {
            for (User user : users) {
                userCache.removeUserFromCache(user.getUsername());
            }
        }
    }

}
