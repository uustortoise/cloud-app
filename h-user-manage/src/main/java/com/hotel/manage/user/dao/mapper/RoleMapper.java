package com.hotel.manage.user.dao.mapper;

import com.hotel.model.user.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RoleMapper {
    Role selectByPrimaryKey(Integer id);

    List<Role> selectByCondition(Role role);

    List<Role> selectByKeyword(@Param("keyword") String keyword);

    List<Role> getByUserId(@Param("userId") Integer userId);

    int insertSelective(Role role);

    int updateSelective(Role role);

    int deleteById(Integer id);

    List<Integer> selectByIds(@Param("ids") List<Integer> ids);
}
