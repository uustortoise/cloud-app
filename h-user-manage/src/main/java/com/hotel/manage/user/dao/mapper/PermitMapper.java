package com.hotel.manage.user.dao.mapper;

import com.hotel.model.user.Permit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PermitMapper {
    Permit selectByPrimaryKey(Integer id);

    List<Permit> selectByCondition(Permit permit);

    List<Permit> selectByKeyword(@Param("keyword") String keyword);

    List<Permit> getByUserId(@Param("userId") Integer userId);

    List<Permit> getByRoleId(@Param("roleId") Integer roleId);

    int insertSelective(Permit permit);

    int updateSelective(Permit permit);

    int deleteById(Integer id);

    List<Integer> selectByIds(@Param("ids") List<Integer> ids);
}
