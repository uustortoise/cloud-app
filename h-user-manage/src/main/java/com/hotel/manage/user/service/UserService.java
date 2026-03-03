package com.hotel.manage.user.service;

import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.User;
import com.hotel.model.user.UserHotel;
import com.hotel.model.user.UserInfo;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;
import java.util.Map;

public interface UserService extends UserDetailsService {
    User getById(Integer id);

    ResponseResult<QueryResult<User>> queryList(Integer pageNum, Integer size, User user);

    ResponseResult<Object> addUser(User user);

    ResponseResult<Object> updateUser(User user);

    ResponseResult<Object> deleteUser(Integer userId);

    ResponseResult<Object> bindRole(Integer userId, Integer roleId);

    ResponseResult<Object> updateRoles(Integer userId, List<Integer> ids);

    ResponseResult<Object> unBindRoleByUserIdAndRoleId(Integer userId, Integer roleId);

    ResponseResult<Object> resetPwd(Integer userId, String newPassword);

    ResponseResult<Object> changerPwd(String token, Integer userId, String oldPassword, String newPassword);

    ResponseResult<Object> getUserRole(Integer userId);

    ResponseResult<Object> getUserPermit(Integer userId);

    ResponseResult<Object> updateUserHotels(Integer userId, List<UserHotel> hotels);

    ResponseResult<Object> getUserHotels(Integer userId);

    ResponseResult<Object> getHotelUsers(String hotelId);

    ResponseResult<Object> notify(Map<String, Object> map);

    void updateUserInfo(UserInfo userInfo, boolean onlyUpdate);

    void removeUserCacheByName(String userName);

    void removeUserNameById(Integer userId);

    void removeAllUserCache();

    Integer getUserDeviceGroupId(Integer userId);

}
