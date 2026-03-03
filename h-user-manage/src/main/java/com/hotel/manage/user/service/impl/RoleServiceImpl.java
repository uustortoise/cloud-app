package com.hotel.manage.user.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.common.exception.ExceptionCast;
import com.hotel.manage.user.dao.mapper.*;
import com.hotel.manage.user.service.RoleService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.cache.SpringCacheBasedUserCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;

@Service
@Slf4j
public class RoleServiceImpl implements RoleService {

    @Resource
    UserMapper userMapper;
    @Resource
    RoleMapper roleMapper;
    @Resource
    UserRoleMapper userRoleMapper;
    @Resource
    RolePermitMapper rolePermitMapper;
    @Resource
    PermitMapper permitMapper;
    @Autowired
    SpringCacheBasedUserCache userCache;

    @Override
    public Role getById(Integer id) {
        return roleMapper.selectByPrimaryKey(id);
    }

    // 查询角色列表
    @Override
    public ResponseResult<QueryResult<Role>> queryList(Integer pageNum, Integer size, Role role) {
        QueryResult<Role> queryResult = new QueryResult<>();
        if (pageNum == null || size == null) {
            List<Role> list = roleMapper.selectByCondition(role);
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<Role> page = PageHelper.startPage(pageNum, size)) {
                List<Role> list = roleMapper.selectByCondition(role);
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @Override
    public ResponseResult<Object> addRole(Role role) {
        if (role == null || !StringUtils.hasLength(role.getKeyword()))
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        checkRoleKey(role.getKeyword());
        role.setCreateDate(new Date());
        int i = roleMapper.insertSelective(role);
        if (i != 1) {
            ExceptionCast.cast(CommonCode.FAIL);
        }
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    public ResponseResult<Object> updateRole(Role role) {
        Role oldRole = roleMapper.selectByPrimaryKey(role.getId());
        checkRoleKey(oldRole, role.getKeyword());
        int i = roleMapper.updateSelective(role);
        if (i == 1) {
            updateUserCache(role.getId());
        } else {
            ExceptionCast.cast(CommonCode.FAIL);
        }
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    public ResponseResult<Object> deleteRole(Integer roleId) {
        List<UserRole> userRoles = userRoleMapper.selectByUserIdAndRoleId(null, roleId);
        if (userRoles.size() > 0) {
            return new ResponseResult<>(CommonCode.ROLE_BEING_USED);
        }
        int i = roleMapper.deleteById(roleId);
        if (i == 1) {
            updateUserCache(roleId);
        } else {
            ExceptionCast.cast(CommonCode.FAIL);
        }
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    @Transactional
    public ResponseResult<Object> bindPermits(Integer roleId, List<Integer> permitIds) {
        Role role = roleMapper.selectByPrimaryKey(roleId);
        if (role == null) {
            return new ResponseResult<>(CommonCode.ROLE_UN_EXISTED);
        }
        updatePermits(roleId, permitIds);
        updateUserCache(roleId);
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    public ResponseResult<Object> bindPermit(Integer roleId, Integer permitId) {
        addPermit(roleId, permitId);
        updateUserCache(roleId);
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    public ResponseResult<Object> unBindPermit(Integer rolePermitId) {
        RolePermit rolePermit = rolePermitMapper.selectByPrimaryKey(rolePermitId);
        if (rolePermit != null) {
            int i = rolePermitMapper.deleteById(rolePermitId);
            if (i == 1) {
                updateUserCache(rolePermit.getRoleId());
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    public ResponseResult<Object> unBindRoleByRoleIdAndPermitId(Integer roleId, Integer permitId) {
        int i = rolePermitMapper.deleteByRoleIdAndPermitId(roleId, permitId);
        if (i == 1) {
            updateUserCache(roleId);
        }
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    private void addPermit(Integer roleId, Integer permitId) {
        Role role = roleMapper.selectByPrimaryKey(roleId);
        if (role == null) {
            ExceptionCast.cast(CommonCode.ROLE_UN_EXISTED);
        }
        Permit permit = permitMapper.selectByPrimaryKey(permitId);
        if (permit == null) {
            ExceptionCast.cast(CommonCode.FAIL);
        }
        RolePermit rolePermit = new RolePermit();
        rolePermit.setRoleId(roleId);
        rolePermit.setPermitId(permitId);
        rolePermit.setCreateDate(new Date());
        int i = rolePermitMapper.insertSelective(rolePermit);
        if (i != 1) {
            ExceptionCast.cast(CommonCode.FAIL);
        }
    }

    @Override
    @Transactional
    public ResponseResult<Object> addRoleInfo(RoleInfo roleInfo) {
        if (roleInfo == null || !StringUtils.hasLength(roleInfo.getKeyword()))
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        checkRoleKey(roleInfo.getKeyword());
        Role role = new Role();
        role.setRoleName(roleInfo.getRoleName());
        role.setKeyword(roleInfo.getKeyword());
        role.setDescription(roleInfo.getDescription());
        role.setCreateDate(new Date());
        int i = roleMapper.insertSelective(role);
        if (i == 1) {
            if (roleInfo.getPermitIds() != null && !roleInfo.getPermitIds().isEmpty())
                rolePermitMapper.insertList(role.getId(), roleInfo.getPermitIds());
        } else {
            ExceptionCast.cast(CommonCode.FAIL);
        }
        return new ResponseResult<>(CommonCode.SUCCESS, role);
    }

    @Override
    @Transactional
    public ResponseResult<Object> updateRoleInfo(RoleInfo roleInfo) {
        Role oldRole = roleMapper.selectByPrimaryKey(roleInfo.getId());
        if (oldRole == null) {
            ExceptionCast.cast(CommonCode.ROLE_UN_EXISTED);
        }
        checkRoleKey(oldRole, roleInfo.getKeyword());
        if (roleInfo.getId() != 1 && roleInfo.getId() != 2) {  //内置的两个角色不允许更新信息
            oldRole.setKeyword(roleInfo.getKeyword());
            oldRole.setRoleName(roleInfo.getRoleName());
            oldRole.setDescription(roleInfo.getDescription());
            oldRole.setCreateDate(null);
            int i = roleMapper.updateSelective(oldRole);
            if (i != 1) {
                ExceptionCast.cast(CommonCode.FAIL);
            }
        }
        rolePermitMapper.deleteByRoleId(roleInfo.getId());
        updatePermits(roleInfo.getId(), roleInfo.getPermitIds());
        updateUserCache(roleInfo.getId());
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    private void updatePermits(Integer roleId, List<Integer> ids) {
        if (roleId == null || ids == null)
            return;
        if (ids.isEmpty()) {
            rolePermitMapper.deleteByRoleId(roleId);
            return;
        }
        //过滤不存在的权限id
        List<Integer> permits = permitMapper.selectByIds(ids);
        //获取角色权限
        List<RolePermit> rolePermits = rolePermitMapper.selectByRoleId(roleId);
        Set<Integer> addIds = new TreeSet<>(permits);
        ArrayList<Integer> deleteIds = new ArrayList<>();
        // 绑定新权限
        if (rolePermits != null && !rolePermits.isEmpty())
            for (RolePermit rolePermit : rolePermits) {
                if (!addIds.remove(rolePermit.getPermitId())) {
                    deleteIds.add(rolePermit.getPermitId());
                }
            }
        if (!addIds.isEmpty())
            rolePermitMapper.insertList(roleId, new ArrayList<>(addIds));
        if (!deleteIds.isEmpty())
            rolePermitMapper.deleteByPermitIds(roleId, deleteIds);
    }

    void checkRoleKey(Role role, String key) {
        if (role == null) {
            ExceptionCast.cast(CommonCode.ROLE_UN_EXISTED);
        }
        if (key != null && !role.getKeyword().equals(key)) {
            List<Role> roles = roleMapper.selectByKeyword(key);
            if (roles.size() > 0) {
                ExceptionCast.cast(CommonCode.ROLE_REPEAT);
            }
        }
    }

    private void checkRoleKey(String keyword) {
        if (!StringUtils.hasLength(keyword))
            return;
        Role param = new Role();
        param.setKeyword(keyword);
        List<Role> roles = roleMapper.selectByCondition(param);
        if (roles.size() > 0) {
            ExceptionCast.cast(CommonCode.ROLE_REPEAT);
        }
    }

    private void updateUserCache(Integer roleId) {
        if (userCache == null || roleId == null)
            return;
        List<User> users = userMapper.selectByRoleId(roleId);
        if (users != null) {
            for (User user : users) {
                userCache.removeUserFromCache(user.getUsername());
            }
        }
    }

}
