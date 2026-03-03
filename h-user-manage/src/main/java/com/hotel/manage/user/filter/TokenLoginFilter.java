package com.hotel.manage.user.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.common.constants.CommonConstants;
import com.hotel.common.utils.MD5Util;
import com.hotel.common.utils.ResponseUtil;
import com.hotel.manage.common.security.TokenEntity;
import com.hotel.manage.common.security.TokenManager;
import com.hotel.manage.user.entity.UserDetailsImpl;
import com.hotel.manage.user.service.UserService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.User;
import com.hotel.model.user.UserInfo;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.util.StringUtils;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class TokenLoginFilter extends UsernamePasswordAuthenticationFilter {

    private TokenManager tokenManager;
    private UserService userService;
    private StringRedisTemplate redisTemplate;
    private AuthenticationManager authenticationManager;

    public TokenLoginFilter(TokenManager tokenManager, UserService userService, StringRedisTemplate redisTemplate, AuthenticationManager authenticationManager) {
        this.tokenManager = tokenManager;
        this.userService = userService;
        this.redisTemplate = redisTemplate;
        this.authenticationManager = authenticationManager;
        this.setPostOnly(false);
        this.setRequiresAuthenticationRequestMatcher(new AntPathRequestMatcher("/user/login", "POST"));
    }

    // 登录认证处理
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {
        // 获取表单提交的数据
        try {
            User user = new ObjectMapper().readValue(request.getInputStream(), User.class);
            // 提交去认证
            UsernamePasswordAuthenticationToken authRequest = new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword());
            return authenticationManager.authenticate(authRequest);
        } catch (IOException ignore) {
        }
        return authenticationManager.authenticate(new UsernamePasswordAuthenticationToken("", ""));
    }

    // 认证成功方法
    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Authentication authResult)
            throws IOException, ServletException {
        // 认证成功，获取用户信息
        UserDetailsImpl user = (UserDetailsImpl) authResult.getPrincipal();
        long time = System.currentTimeMillis();
        Integer deviceGroupId = userService.getUserDeviceGroupId(user.getId());
        // 生成token, 加入时间戳使每次登录生成的token都不相同
        TokenEntity tokenEntity = new TokenEntity();
        tokenEntity.setUserId(user.getId());
        tokenEntity.setUsername(user.getUsername());
        tokenEntity.setDeviceGroupId(deviceGroupId);
        tokenEntity.setPasswordModifyTarget(MD5Util.getStringMD5(MD5Util.getStringMD5(user.getPassword())));

//        List<String> permits = PermitUtil.getPermit(user);
        // 角色
//        boolean hasAdmin = false;
//        List<Role> roles = user.getRoles();
//        for (Role role : roles) {
//            if (role != null && !StringUtil.isEmpty(role.getKeyword())) {
//                permits.add("ROLE_" + role.getKeyword());
//                if ("admin".equals(role.getKeyword())) {
//                    hasAdmin = true;
//                    break;
//                }
//            }
//        }

//        tokenEntity.setAuthorizations(permits);
        String token = tokenManager.createToken(tokenEntity);

//        // 把用户id和用户权限放到redis
//        redisTemplate.opsForValue().set(RedisConstants.AUTH_PERMIT + user.getId().toString()
//                , JSON.toJSONString(permits), RedisConstants.AUTH_TOKEN_EXPIRES, TimeUnit.MINUTES);
//        redisTemplate.opsForValue().set(RedisConstants.AUTH_TOKEN + token
//                , user.getId().toString(), RedisConstants.AUTH_TOKEN_EXPIRES, TimeUnit.MINUTES);

        UserDetailsImpl loginUserInfo = (UserDetailsImpl) authResult.getPrincipal();

        //更新设备信息
        if (request.getHeader("channel") != null) {
            String channel = request.getHeader("channel");
            String deviceToken = request.getHeader("deviceToken");
            if (StringUtils.hasLength(deviceToken)) {
                UserInfo userInfo = new UserInfo();
                try {
                    userInfo.setDeviceType(Integer.parseInt(channel));
                } catch (Exception ignore) {
                    userInfo.setDeviceType(Integer.parseInt(CommonConstants.CHANNEL_DEFAULT));
                }
                userInfo.setUserId(loginUserInfo.getId());
                userInfo.setDeviceToken(deviceToken);
                userService.updateUserInfo(userInfo, false);
            }
        }

        // 返回token
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("id", loginUserInfo.getId());
        map.put("nickName", loginUserInfo.getNickName());
        map.put("userName", loginUserInfo.getUsername());
        map.put("UHID", loginUserInfo.getUHID());
        map.put("groupId", deviceGroupId);
//        map.put("hasAdmin", hasAdmin);
        ResponseUtil.out(response, new ResponseResult<>(CommonCode.SUCCESS, map));
    }

    // 认证失败方法
    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response, AuthenticationException failed) throws IOException, ServletException {
        SecurityContextHolder.clearContext();

        Map<String, String> map = new HashMap<>();
//        if (failed instanceof UsernameNotFoundException) {
//            map.put("msg", "用户不存在");
//        } else if (failed instanceof BadCredentialsException) {
//            map.put("msg", "密码错误");
//        }
        if (failed instanceof DisabledException) {
            map.put("msg", "用户已被禁用");
        } else {
            map.put("msg", "用户名或密码错误");
        }
        // 返回认证失败
        ResponseUtil.out(response, new ResponseResult<>(CommonCode.LOGIN_ERROR, map));
    }
}
