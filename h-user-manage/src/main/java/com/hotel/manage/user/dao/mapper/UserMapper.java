package com.hotel.manage.user.dao.mapper;

import com.hotel.model.user.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {
    User selectByPrimaryKey(Integer id);

    User getByUserName(String userName);

    List<User> selectByCondition(User user);

    List<User> selectByRoleId(@Param("roleId") Integer roleId);

    List<User> selectByPermitId(@Param("permitId") Integer permitId);

    List<User> selectByHotelId(@Param("hotelId") String hotelId);

    int insertSelective(User user);

    int updateSelective(User user);

    int deleteUser(User user);
}
