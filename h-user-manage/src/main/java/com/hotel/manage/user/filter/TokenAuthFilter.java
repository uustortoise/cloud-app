package com.hotel.manage.user.filter;

import com.github.pagehelper.util.StringUtil;
import com.hotel.common.utils.MD5Util;
import com.hotel.common.utils.ResponseUtil;
import com.hotel.manage.common.security.TokenEntity;
import com.hotel.manage.common.security.TokenManager;
import com.hotel.manage.user.entity.UserDetailsImpl;
import com.hotel.manage.user.service.UserService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.result.ResponseResult;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class TokenAuthFilter extends BasicAuthenticationFilter {

    private TokenManager tokenManager;
    private UserService userService;
    private StringRedisTemplate redisTemplate;

    public TokenAuthFilter(TokenManager tokenManager, UserService userService, AuthenticationManager authenticationManager
            , StringRedisTemplate redisTemplate) {
        super(authenticationManager);
        this.tokenManager = tokenManager;
        this.userService = userService;
        this.redisTemplate = redisTemplate;
    }

    // 每次请求都会检查是否认证
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        // 获取当前认证成功用户的权限
        String token = request.getHeader("token");
        String channel = request.getHeader("channel");
        if (token == null) {
            // 需登录
            ResponseUtil.out(response, new ResponseResult<>(CommonCode.UNAUTHENTICATED));
            return;
        }
        TokenEntity tokenEntity = null;
        Integer userId = null;
        Integer deviceGroupId = null;
        String username = "";
        String passwordModifyTarget = "";
//        List<String> authorizations = null;
        try {
            tokenEntity = tokenManager.parserToken(token);
            userId = tokenEntity.getUserId();
            deviceGroupId = tokenEntity.getDeviceGroupId();
            username = tokenEntity.getUsername();
            passwordModifyTarget = tokenEntity.getPasswordModifyTarget();
//            authorizations = tokenEntity.getAuthorizations();
        } catch (ExpiredJwtException e) {
            ResponseUtil.out(response, new ResponseResult<>(CommonCode.TOKEN_EXPIRE));
            return;
        } catch (Exception e) {
//            redisTemplate.delete(RedisConstants.AUTH_TOKEN + token);
            ResponseUtil.out(response, new ResponseResult<>(CommonCode.TOKEN_ILLEGAL));
            return;
        }

        if (userId == null || StringUtil.isEmpty(username)) {
            // 无权限
            ResponseUtil.out(response, new ResponseResult<>(CommonCode.NO_ACCESS));
            return;
        }
        // 验证token是否过期
//        String tokenId = redisTemplate.opsForValue().get(RedisConstants.AUTH_TOKEN + token);
//        if (!StringUtils.hasLength(tokenId) || !userId.toString().equals(tokenId)) {
//            ResponseUtil.out(response, new ResponseResult<>(CommonCode.TOKEN_EXPIRE));
//            return;
//        }
        UserDetailsImpl userDetails = (UserDetailsImpl) userService.loadUserByUsername(username);
        //校验是否修改过密码
//        if (SecurityContextHolder.getContext().getAuthentication() == null) {
//            userDetails = (User) userService.loadUserByUsername(username);
//        } else {
//            userDetails = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//        }
        if (userDetails == null) {
            SecurityContextHolder.getContext().setAuthentication(null);
            ResponseUtil.out(response, new ResponseResult<>(CommonCode.USER_NOT_FOUND));
            return;
        } else if (!userDetails.isEnabled()) {
            SecurityContextHolder.getContext().setAuthentication(null);
            ResponseUtil.out(response, new ResponseResult<>(CommonCode.USER_DISABLE));
            return;
        }
        if (passwordModifyTarget == null
                || !passwordModifyTarget.equals(MD5Util.getStringMD5(MD5Util.getStringMD5(userDetails.getPassword())))) {
            //密码已经修改，重置数据，重新登录
//            redisTemplate.delete(RedisConstants.AUTH_TOKEN + token);
            SecurityContextHolder.getContext().setAuthentication(null);
            ResponseUtil.out(response, new ResponseResult<>(CommonCode.TOKEN_INVALID));
            return;
        }

        //更新权限信息
//        String permits = redisTemplate.opsForValue().get(RedisConstants.AUTH_PERMIT + userId);
//        if (StringUtils.hasLength(permits)) {
//            authorizations = JsonUtils.toList(permits, String.class);
//        } else {
//            authorizations = PermitUtil.getPermit(userDetails);
//            redisTemplate.opsForValue().set(RedisConstants.AUTH_PERMIT + userDetails.getId().toString()
//                    , JSON.toJSONString(permits));
//        }

        // 将userId放到请求属性中。
        request.setAttribute("userId", userId);
        // 将deviceGroupId放到请求属性中。
        request.setAttribute("deviceGroupId", deviceGroupId);
        // 将channel放到请求属性中。
        request.setAttribute("channel", channel);
        // 将tokenEntity放到请求属性中。
        request.setAttribute("tokenEntity", tokenEntity);
        // 刷新token
//        redisTemplate.expire(RedisConstants.AUTH_TOKEN + token, RedisConstants.AUTH_TOKEN_EXPIRES
//                , TimeUnit.MINUTES);  // 重新token过期时间为30分钟
//        redisTemplate.expire(RedisConstants.AUTH_PERMIT + userDetails.getId().toString(), RedisConstants.AUTH_TOKEN_EXPIRES
//                , TimeUnit.MINUTES);  // 重新token过期时间为30分钟

        // 获取JWT中携带的权限
//        Collection<GrantedAuthority> authorities = new ArrayList<>();
//        if (authorizations != null) {
//            for (String authorization : authorizations) {
//                if (StringUtils.hasLength(authorization)) {
//                    authorities.add(new SimpleGrantedAuthority(authorization));
//                }
//            }
//        }
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails
                , null, userDetails.getAuthorities());
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        chain.doFilter(request, response);
    }

}
