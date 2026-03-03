package com.hotel.manage.user.dao.mapper;

import com.hotel.model.user.UserInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserInfoMapper {

    List<UserInfo> selectByUserId(Integer userId);

    List<UserInfo> selectByCondition(UserInfo userInfo);

    UserInfo selectByUserIdAndDeviceType(Integer userId, Integer deviceType);

    int insertSelective(UserInfo userInfo);

    int updateSelective(UserInfo userInfo);

    int deleteById(Integer id);

    int deleteByUserIdAndDeviceType(Integer userId, Integer deviceType);

    List<UserInfo> getByHotelId(String hotelId, Integer deviceType);

    List<UserInfo> getByDeviceType(Integer deviceType);

    List<UserInfo> getByDeviceTypeAndUHID(Integer deviceType, @Param("uhids") List<String> uhids);

}
