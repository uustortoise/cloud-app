package com.hotel.manage.user.dao.mapper;

import com.hotel.model.user.UserHotel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserHotelMapper {

    List<UserHotel> selectByUserId(@Param("userId") Integer userId);

    int insertList(@Param("hotels") List<UserHotel> hotels);

    int updateList(@Param("hotels") List<UserHotel> hotels);

    int deleteByUserId(@Param("userId") Integer userId);

    int deleteByHotelIds(@Param("userId") Integer userId, @Param("hotelIds") List<String> hotelIds);


}
