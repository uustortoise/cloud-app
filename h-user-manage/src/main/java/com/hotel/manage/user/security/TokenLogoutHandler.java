package com.hotel.manage.user.security;

import com.hotel.common.constants.CommonConstants;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.manage.common.security.TokenEntity;
import com.hotel.manage.common.security.TokenManager;
import com.hotel.common.utils.ResponseUtil;
import com.hotel.model.user.UserInfo;
import com.hotel.manage.user.service.UserService;
import io.jsonwebtoken.lang.Strings;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class TokenLogoutHandler implements LogoutHandler {

    private UserService userService;
    private TokenManager tokenManager;
    private StringRedisTemplate redisTemplate;

    public TokenLogoutHandler(TokenManager tokenManager, UserService userService, StringRedisTemplate redisTemplate) {
        this.tokenManager = tokenManager;
        this.userService = userService;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        //从head中获取token
        String token = request.getHeader("token");
        //token不为空 移除token, 从redis中删除token
        if (token != null) {
            //移除
//            tokenManager.removeToken(token);
            Integer userId = null;
            try {
                TokenEntity tokenEntity = tokenManager.parserToken(token);
                if (tokenEntity != null) {
                    userId = tokenEntity.getUserId();
                    String channel = request.getHeader("channel");
                    if (userId != null && Strings.hasLength(channel)) {
                        UserInfo userInfo = new UserInfo();
                        try {
                            userInfo.setDeviceType(Integer.parseInt(channel));
                        } catch (Exception ignore) {
                            userInfo.setDeviceType(Integer.parseInt(CommonConstants.CHANNEL_DEFAULT));
                        }
                        userInfo.setUserId(userId);
                        userInfo.setDeviceToken("");
                        userService.updateUserInfo(userInfo, true);
                    }
                }
            } catch (Exception ignore) {
            }
//            if (userId != null) {
//                redisTemplate.delete(RedisConstants.AUTH_TOKEN + token);
//            }
        }
        ResponseUtil.out(response, new ResponseResult<>(CommonCode.SUCCESS));
    }
}
