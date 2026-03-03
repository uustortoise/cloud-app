package com.hotel.manage.user.dao.mapper;

import com.hotel.model.user.RolePermit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RolePermitMapper {

    RolePermit selectByPrimaryKey(Integer id);

    int insertSelective(RolePermit rolePermit);

    int deleteById(Integer id);

    int deleteByRoleId(Integer roleId);

    int deleteByRoleIdAndPermitId(Integer roleId, Integer permitId);

    List<RolePermit> selectByPermitId(@Param("permitId") Integer permitId);

    List<RolePermit> selectByRoleId(@Param("roleId") Integer roleId);

    int insertList(@Param("roleId") Integer roleId, @Param("permitIds") List<Integer> permitIds);

    int deleteByPermitIds(@Param("roleId") Integer roleId, @Param("permitIds") List<Integer> permitIds);
}
