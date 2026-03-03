package com.hotel.manage.user.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.common.constants.CommonConstants;
import com.hotel.common.constants.SecurityConstants;
import com.hotel.common.exception.ExceptionCast;
import com.hotel.common.utils.PushUtil;
import com.hotel.manage.user.dao.mapper.*;
import com.hotel.manage.user.entity.UserDetailsImpl;
import com.hotel.manage.user.service.UserService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.*;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.cache.SpringCacheBasedUserCache;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Resource
    UserMapper userMapper;
    @Resource
    RoleMapper roleMapper;
    @Resource
    PermitMapper permitMapper;
    @Resource
    UserRoleMapper userRoleMapper;
    @Resource
    UserHotelMapper userHotelMapper;
    @Resource
    UserInfoMapper userInfoMapper;
    @Resource
    UserDeviceGroupMapper userDeviceGroupMapper;
    @Resource
    BCryptPasswordEncoder passwordEncoder;
    @Autowired
    StringRedisTemplate redisTemplate;
    @Autowired
    SpringCacheBasedUserCache userCache;

    @Override
    public User getById(Integer id) {
        return userMapper.selectByPrimaryKey(id);
    }

    // 查询用户列表
    @Override
    public ResponseResult<QueryResult<User>> queryList(Integer pageNum, Integer size, User user) {
        QueryResult<User> queryResult = new QueryResult<>();
        try (Page<User> page = PageHelper.startPage(pageNum, size)) {
            List<User> list = userMapper.selectByCondition(user);
            // 过滤掉密码，
            list.forEach(x -> {
                x.setPassword(null);
            });
            queryResult.setTotal(page.getTotal());
            queryResult.setDataList(list);
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @Override
    @Transactional
    public ResponseResult<Object> addUser(User user) {
        User queryUser = userMapper.getByUserName(user.getUsername());
        if (queryUser != null) {
            return new ResponseResult<>(CommonCode.USER_EXISTED);
        }
        if (user.getState() > 1 || user.getState() < -1) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        int i = userMapper.insertSelective(user);
        if (i != 1) {
            ExceptionCast.cast(CommonCode.FAIL);
        }
        user.setPassword(null);
        bindRoles(user.getId(), user.getRoleIds());
        return new ResponseResult<>(CommonCode.SUCCESS, user);
    }

    @Override
    @Transactional
    public ResponseResult<Object> updateUser(User user) {
        // 用户名不可修改
//        user.setUsername(null);
        User oldUser = userMapper.selectByPrimaryKey(user.getId());
        if (oldUser == null)
            return new ResponseResult<>(CommonCode.USER_UN_EXISTED);
        String oldUsername = oldUser.getUsername();
        if (user.getUsername() != null && !user.getUsername().equals(oldUsername)) {
            // 用户名不可重复
            User queryUser = userMapper.getByUserName(user.getUsername());
            if (queryUser != null) {
                return new ResponseResult<>(CommonCode.USER_EXISTED);
            }
        }
        if (oldUser.getState() == -1) {
            return new ResponseResult<>(CommonCode.USER_UN_EXISTED);
        }

        if (user.getState() != null) {
            if (user.getState() > 1 || user.getState() < -1) {
                return new ResponseResult<>(CommonCode.INVALID_PARAM);
            }
        }

        int i = userMapper.updateSelective(user);
        if (i != 1) {
            ExceptionCast.cast(CommonCode.FAIL);
        }
        bindRoles(user.getId(), user.getRoleIds());
        removeUserNameById(user.getId());
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    public ResponseResult<Object> deleteUser(Integer userId) {
        User oldUser = userMapper.selectByPrimaryKey(userId);
        if (oldUser == null)
            return new ResponseResult<>(CommonCode.USER_UN_EXISTED);
        oldUser.setUsername("delete." + oldUser.getId() + "." + oldUser.getUsername());
        int i = userMapper.deleteUser(oldUser);
        if (i == 1) {
            removeUserNameById(userId);
        } else {
            ExceptionCast.cast(CommonCode.FAIL);
        }
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    public ResponseResult<Object> bindRole(Integer userId, Integer roleId) {
        List<UserRole> userRoles = userRoleMapper.selectByUserIdAndRoleId(userId, roleId);
        if (userRoles.size() >= 1) {
            return new ResponseResult<>(CommonCode.SUCCESS);
        }
        User user = userMapper.selectByPrimaryKey(userId);
        if (user == null) {
            ExceptionCast.cast(CommonCode.USER_UN_EXISTED);
        }
        Role role = roleMapper.selectByPrimaryKey(roleId);
        if (role == null) {
            ExceptionCast.cast(CommonCode.ROLE_UN_EXISTED);
        }
        UserRole userRole = new UserRole();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        userRole.setCreateDate(new Date());
        int i = userRoleMapper.insertSelective(userRole);
        if (i == 1) {
            removeUserNameById(userId);
        } else {
            ExceptionCast.cast(CommonCode.FAIL);
        }
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    @Transactional
    public ResponseResult<Object> updateRoles(Integer userId, List<Integer> ids) {
        User user = userMapper.selectByPrimaryKey(userId);
        if (user == null)
            return new ResponseResult<>(CommonCode.USER_UN_EXISTED);
        bindRoles(userId, ids);
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    public ResponseResult<Object> unBindRoleByUserIdAndRoleId(Integer userId, Integer roleId) {
        int i = userRoleMapper.deleteByUserIdAndRoleId(userId, roleId);
        if (i == 1) {
            removeUserNameById(userId);
        }
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
        UserDetails userFromCache = userCache.getUserFromCache(userName);
        if (null != userFromCache) {
            return userFromCache;
        }
        User user = userMapper.getByUserName(userName);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        //查询用户的角色信息，并返回存入user中
        List<Role> roles = roleMapper.getByUserId(user.getId());
        List<Permit> permits = permitMapper.getByUserId(user.getId());
        user.setRoles(roles);
        user.setPermits(permits);
        UserDetailsImpl userDetails = new UserDetailsImpl(user);
        userCache.putUserInCache(userDetails);
        return userDetails;
    }

    @Override
    public ResponseResult<Object> resetPwd(Integer userId, String newPassword) {
        User user = userMapper.selectByPrimaryKey(userId);
        if (user == null) {
            return new ResponseResult<>(CommonCode.USER_UN_EXISTED);
        }
        return changerPwd(userId, newPassword, user);
    }

    @Override
    public ResponseResult<Object> changerPwd(String token, Integer userId, String oldPassword, String newPassword) {
        // 1.比对旧密码
        User user = userMapper.selectByPrimaryKey(userId);
        if (user == null) {
            return new ResponseResult<>(CommonCode.USER_UN_EXISTED);
        }
        String password = user.getPassword();
        // 比对不成功
        if (!passwordEncoder.matches(oldPassword, password)) {
            return new ResponseResult<>(CommonCode.PASSWORD_FAIL);
        }
        //        if (result.isSuccess())
//            redisTemplate.delete(RedisConstants.AUTH_TOKEN + token);
        return changerPwd(userId, newPassword, user);
    }

    @Override
    public void removeUserCacheByName(String userName) {
        if (userCache != null)
            userCache.removeUserFromCache(userName);
    }

    @Override
    public void removeUserNameById(Integer userId) {
        User user = userMapper.selectByPrimaryKey(userId);
        if (user != null)
            removeUserCacheByName(user.getUsername());
    }

    @Override
    public void removeAllUserCache() {
        Set<String> keys = redisTemplate.keys("user:cache*");
        if (keys != null && keys.size() > 0) {
            for (String key : keys) {
                redisTemplate.delete(key);
            }
        }
    }

    @Override
    public Integer getUserDeviceGroupId(Integer userId) {
        LambdaQueryWrapper<UserDeviceGroup> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserDeviceGroup::getUserId, userId);
        List<UserDeviceGroup> userDeviceGroup = userDeviceGroupMapper.selectList(queryWrapper);
        if (userDeviceGroup != null && !userDeviceGroup.isEmpty()) {
            return userDeviceGroup.get(0).getGroupId();
        }
        return null;
    }

    @NotNull
    private ResponseResult<Object> changerPwd(Integer userId, String newPassword, User user) {
        User param = new User();
        String newEncode = passwordEncoder.encode(newPassword);
        param.setId(userId);
        param.setPassword(newEncode);
        param.setUpdateDate(new Date());
        int i = userMapper.updateSelective(param);
        if (i != 1) {
            ExceptionCast.cast(CommonCode.FAIL);
        }
        removeUserCacheByName(user.getUsername());
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    public ResponseResult<Object> getUserRole(Integer userId) {
        List<Role> byUserId = roleMapper.getByUserId(userId);
        return new ResponseResult<>(CommonCode.SUCCESS, byUserId);
    }

    @Override
    public ResponseResult<Object> getUserPermit(Integer userId) {
        List<Permit> byUserId = permitMapper.getByUserId(userId);
        return new ResponseResult<>(CommonCode.SUCCESS, byUserId);
    }

    @Override
    @Transactional
    public ResponseResult<Object> updateUserHotels(Integer userId, List<UserHotel> hotels) {
        User oldUser = userMapper.selectByPrimaryKey(userId);
        if (oldUser == null)
            return new ResponseResult<>(CommonCode.USER_UN_EXISTED);
        if (hotels == null || hotels.isEmpty()) {     //直接清空
            userHotelMapper.deleteByUserId(userId);
            return new ResponseResult<>(CommonCode.SUCCESS);
        }
        //获取用户酒店信息
        List<UserHotel> userHotels = userHotelMapper.selectByUserId(userId);
        if (userHotels.isEmpty()) {
            userHotelMapper.insertList(hotels);
            return new ResponseResult<>(CommonCode.SUCCESS);
        } else {
            Map<String, UserHotel> old = userHotels.stream().collect(Collectors.toMap(UserHotel::getHotelId, h -> h));
            ArrayList<UserHotel> update = new ArrayList<>();
            ArrayList<UserHotel> add = new ArrayList<>();
            ArrayList<String> deleteIds = new ArrayList<>();

            for (UserHotel userHotel : hotels) {
                UserHotel o = old.remove(userHotel.getHotelId());
                if (o == null) {
                    add.add(userHotel);
                } else {
                    o.setHotelName(userHotel.getHotelName());
                    o.setHotelInfo(userHotel.getHotelInfo());
                    update.add(o);
                }
            }
            old.values().forEach(userHotel -> deleteIds.add(userHotel.getHotelId()));

            if (!add.isEmpty())
                userHotelMapper.insertList(add);
            if (!update.isEmpty())
                userHotelMapper.updateList(update);
            if (!deleteIds.isEmpty())
                userHotelMapper.deleteByHotelIds(userId, deleteIds);
        }
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    public ResponseResult<Object> getUserHotels(Integer userId) {
        User oldUser = userMapper.selectByPrimaryKey(userId);
        if (oldUser == null)
            return new ResponseResult<>(CommonCode.USER_UN_EXISTED);
        return new ResponseResult<>(CommonCode.SUCCESS, userHotelMapper.selectByUserId(userId));
    }

    @Override
    public ResponseResult<Object> getHotelUsers(String hotelId) {
        List<User> list = userMapper.selectByHotelId(hotelId);
        JSONArray jsonArray = new JSONArray();
        list.forEach(user -> {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("id", user.getId());
            jsonObject.put("nickName", user.getNickName());
            jsonObject.put("userName", user.getUsername());
            jsonObject.put("UHID", user.getUHID());
            jsonArray.add(jsonObject);
        });
        return new ResponseResult<>(CommonCode.SUCCESS, jsonArray);
    }

    @Override
    public ResponseResult<Object> notify(Map<String, Object> map) {
        String type = map.get("type").toString();
        String title = map.get("title").toString();
        String content = map.get("content").toString();
        String hotelId = map.get("hotel_id").toString();
        String appName = map.getOrDefault("app_name", "").toString().toLowerCase();
        String uhids = map.getOrDefault("uhids", "").toString();
        Map<String, String> extra = (Map<String, String>) map.get("extra");
        HashMap<String, String> fields = new HashMap<>();
        fields.put("type", type);
        if (extra != null) {
            fields.putAll(extra);
        }
        String tokens = getTokens(hotelId, Integer.parseInt(CommonConstants.CHANNEL_ANDROID));
        if (StringUtils.isNotBlank(appName) && appName.contains(CommonConstants.PUSH_APP_NAME_HOTEL)) {
            //安卓用户
            if (!tokens.isEmpty()) {
                try {
                    PushUtil.sendAndroidListCast(tokens, title, title, content
                            , fields);
                } catch (Exception e) {
                    log.error(">>>>>>>>>>>>>>>>app推送消息失败!", e);
                }
            }
        }
        if (StringUtils.isNotBlank(appName) && appName.contains(CommonConstants.PUSH_APP_NAME_ALIONZ)) {
            //获取alionz安卓用户
            if (StringUtils.isBlank(uhids)) {
                tokens = getTokens(hotelId, Integer.parseInt(CommonConstants.CHANNEL_ANDROID_ALIONZ));
            } else {
                tokens = getTokensByUHID(Integer.parseInt(CommonConstants.CHANNEL_ANDROID_ALIONZ), Arrays.asList(uhids.split(",")));
            }
            if (!tokens.isEmpty()) {
                try {
                    PushUtil.sendAndroidListCast(SecurityConstants.APPKEY_ANDROID_ALIONZ
                            , SecurityConstants.APPSECRET_ANDROID_ALIONZ, tokens, title, title, content
                            , fields);
                } catch (Exception e) {
                    log.error(">>>>>>>>>>>>>>>>app推送消息失败!", e);
                }
            }

        }
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    public void updateUserInfo(UserInfo userInfo, boolean onlyUpdate) {
        UserInfo old = userInfoMapper.selectByUserIdAndDeviceType(userInfo.getUserId(), userInfo.getDeviceType());
        if (old == null) {
            if (!onlyUpdate)
                userInfoMapper.insertSelective(userInfo);
            return;
        }
        old.setDeviceToken(userInfo.getDeviceToken());
        old.setUpdateDate(null);
        userInfoMapper.updateSelective(old);
    }

    private void bindRoles(Integer userId, List<Integer> rolesIds) {
        if (userId == null || rolesIds == null || userId == 1)
            return;
        if (rolesIds.isEmpty()) {
            userRoleMapper.deleteByUserId(userId);
            return;
        }
        //过滤不存在的角色id
        List<Integer> roles = roleMapper.selectByIds(rolesIds);
        //获取角色权限
        List<UserRole> userRoles = userRoleMapper.selectByUserId(userId);
        Set<Integer> addIds = new TreeSet<>(roles);
        addIds.remove(1); //移除系统管理员角色
        ArrayList<Integer> deleteIds = new ArrayList<>();
        // 绑定新角色
        if (userRoles != null && !userRoles.isEmpty())
            for (UserRole userRole : userRoles) {
                if (!addIds.remove(userRole.getRoleId())) {
                    deleteIds.add(userRole.getRoleId());
                }
            }
        if (!addIds.isEmpty())
            userRoleMapper.insertList(userId, new ArrayList<>(addIds));
        if (!deleteIds.isEmpty())
            userRoleMapper.deleteByRoleIds(userId, deleteIds);
    }

    private String getTokens(String hotelId, int deviceType) {
        List<UserInfo> userInfos = userInfoMapper.getByHotelId(hotelId, deviceType);
        StringBuilder tokens = new StringBuilder();
        if (userInfos != null && !userInfos.isEmpty()) {
            for (UserInfo userInfo : userInfos) {
                if (StringUtils.isNotBlank(userInfo.getDeviceToken()))
                    tokens.append(userInfo.getDeviceToken()).append(",");
            }
        }
        if (tokens.length() > 0) {
            tokens.deleteCharAt(tokens.length() - 1);
        }
        return tokens.toString();
    }

    private String getTokensByUHID(int deviceType, List<String> uhids) {
        List<UserInfo> userInfos = userInfoMapper.getByDeviceTypeAndUHID(deviceType, uhids);
        StringBuilder tokens = new StringBuilder();
        if (userInfos != null && !userInfos.isEmpty()) {
            for (UserInfo userInfo : userInfos) {
                if (StringUtils.isNotBlank(userInfo.getDeviceToken()))
                    tokens.append(userInfo.getDeviceToken()).append(",");
            }
        }
        if (tokens.length() > 0) {
            tokens.deleteCharAt(tokens.length() - 1);
        }
        return tokens.toString();
    }

}
