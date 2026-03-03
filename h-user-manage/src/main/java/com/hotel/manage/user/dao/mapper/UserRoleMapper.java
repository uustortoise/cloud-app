package com.hotel.manage.user.dao.mapper;

import com.hotel.model.user.UserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserRoleMapper {

    int insertSelective(UserRole userRole);

    int deleteById(Integer id);

    int deleteByUserId(@Param("userId") Integer userId);

    int deleteByUserIdAndRoleId(Integer userId, Integer roleId);

    List<UserRole> selectByUserId(@Param("userId") Integer userId);

    List<UserRole> selectByUserIdAndRoleId(@Param("userId") Integer userId, @Param("roleId") Integer roleId);

    int insertList(@Param("userId") Integer userId, @Param("roleIds") List<Integer> roleIds);

    int deleteByRoleIds(@Param("userId") Integer userId, @Param("roleIds") List<Integer> roleIds);

}
