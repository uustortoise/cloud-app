package com.hotel.manage.common.security;

import com.hotel.common.constants.RedisConstants;
import io.jsonwebtoken.*;
import io.swagger.models.auth.In;

import java.util.Date;

public class TokenManager {

    private String tokenKey = "";

    public TokenManager(String tokenKey) {
        this.tokenKey = tokenKey;
    }

    public String createToken(TokenEntity tokenEntity) {

        Integer userId = tokenEntity.getUserId();
        Integer deviceGroupId = tokenEntity.getDeviceGroupId();
        String username = tokenEntity.getUsername();
        String passwordModifyTarget = tokenEntity.getPasswordModifyTarget();
//        List<String> authorizations = tokenEntity.getAuthorizations();
//        String join = org.apache.tomcat.util.buf.StringUtils.join(authorizations, ',');

        long expirationDate = RedisConstants.AUTH_TOKEN_EXPIRES * 60000;

        JwtBuilder builder = Jwts.builder().setIssuedAt(new Date())    // 创建时间
                .setExpiration(new Date(System.currentTimeMillis() + expirationDate))
                .setSubject(username)
                .claim("userId", userId)
                .claim("deviceGroupId", deviceGroupId)
                .claim("username", username)
//                .claim("authorizations", join)
                .claim("passwordModifyTarget", passwordModifyTarget)
                .claim("createDate", System.currentTimeMillis())
                .signWith(SignatureAlgorithm.HS512, tokenKey)
                .compressWith(CompressionCodecs.GZIP);
        if (deviceGroupId != null) {
            builder.claim("deviceGroupId", deviceGroupId);
        }
        return builder.compact();
    }

    public TokenEntity parserToken(String token) {
        TokenEntity tokenEntity = new TokenEntity();
        Claims claims = Jwts.parser()
                .setSigningKey(tokenKey)
                .parseClaimsJws(token)
                .getBody();

        Integer userId = claims.get("userId", Integer.class);
        Integer deviceGroupId = claims.get("deviceGroupId", Integer.class);
        String username = claims.get("username", String.class);
//        String authorizations = claims.get("authorizations", String.class);
        String passwordModifyTarget = claims.get("passwordModifyTarget", String.class);
        Long createDate = claims.get("createDate", Long.class);
        tokenEntity.setUserId(userId);
        tokenEntity.setDeviceGroupId(deviceGroupId);
        tokenEntity.setCreateDate(createDate);
        tokenEntity.setUsername(username);
        tokenEntity.setPasswordModifyTarget(passwordModifyTarget);

//        if (!StringUtils.hasLength(authorizations)){
//            String[] split = authorizations.split(",");
//            List<String> strings = Arrays.asList(split);
//            tokenEntity.setAuthorizations(strings);
//        }

        return tokenEntity;
    }

}
