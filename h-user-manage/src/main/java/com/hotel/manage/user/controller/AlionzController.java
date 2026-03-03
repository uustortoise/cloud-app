package com.hotel.manage.user.controller;

import com.hotel.api.user.AlionzControllerApi;
import com.hotel.common.constants.RedisConstants;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.common.utils.JsonUtils;
import com.hotel.common.utils.ProxyHttpUtil;
import com.hotel.manage.config.ApiProperties;
import com.hotel.model.user.AlionzOauth;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/alionzApi")
@Slf4j
public class AlionzController implements AlionzControllerApi {

    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private ApiProperties prop;
    @Autowired
    private StringRedisTemplate redisTemplate;

    @GetMapping("/refreshToken")
    public ResponseResult<Object> refreshToken() {
        AlionzOauth alionzOauth = checkNeedToLoginOrRefresh(false);
        return new ResponseResult<>(alionzOauth == null ? CommonCode.FAIL : CommonCode.SUCCESS);
    }

    @Override
    @RequestMapping("/**")
    public ResponseEntity<byte[]> handleRequest(HttpServletRequest request, byte[] body) throws URISyntaxException {
        String path = request.getRequestURI();
        path = path.substring(request.getContextPath().length() + "/alionzApi/".length());
        AlionzOauth alionzOauth = checkNeedToLoginOrRefresh(false);
        if (alionzOauth == null) {
            return new ResponseEntity<>("Invalid user credentials".getBytes(StandardCharsets.UTF_8), ProxyHttpUtil.getResponseHeaders(new HttpHeaders()), HttpStatus.UNAUTHORIZED);
        }
        MultiValueMap<String, String> header = new LinkedMultiValueMap<>();
        header.add("Authorization", "Bearer " + alionzOauth.getAccessToken());
        ResponseEntity<byte[]> response = ProxyHttpUtil.handleRequest(prop.getAlionzUrl(), path, header, restTemplate, request, body);
        if (response.getStatusCode() == HttpStatus.UNAUTHORIZED) {
            alionzOauth = checkNeedToLoginOrRefresh(true);
            if (alionzOauth == null) {
                return new ResponseEntity<>("Invalid user credentials".getBytes(StandardCharsets.UTF_8), ProxyHttpUtil.getResponseHeaders(new HttpHeaders()), HttpStatus.UNAUTHORIZED);
            }
            header.add("Authorization", "Bearer " + alionzOauth.getAccessToken());
        } else if (response.getStatusCode().is2xxSuccessful()) {
            return response;
        }
        return ProxyHttpUtil.handleRequest(prop.getAlionzUrl(), path, header, restTemplate, request, body);
    }

    private AlionzOauth getAlionzOauth() {
        String oauthStr = redisTemplate.opsForValue().get(RedisConstants.ALIZON_AUTH);
        try {
            if (StringUtils.hasLength(oauthStr)) {
                return JsonUtils.toBean(oauthStr, AlionzOauth.class);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private AlionzOauth checkNeedToLoginOrRefresh(boolean forceRefresh) {
        AlionzOauth alionzOauth = getAlionzOauth();
        if (alionzOauth == null) {
            return login();
        } else {
            if (forceRefresh || alionzOauth.getRequestTime() + 85000000 < System.currentTimeMillis()) {
                alionzOauth = refreshToken(alionzOauth);
                if (alionzOauth != null)
                    return alionzOauth;
                return login();
            }
            return alionzOauth;
        }
    }

    private AlionzOauth login() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("username", prop.getAlionzUser());
        params.add("password", prop.getAlionzPwd());

        HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(params, headers);
        try {
            ResponseEntity<AlionzOauth> responseEntity = restTemplate.postForEntity(prop.getAlionzUrl() + "v0/proxy_oauth2/login", requestEntity, AlionzOauth.class);
            if (responseEntity.getStatusCode().is2xxSuccessful()) {
                AlionzOauth alionzOauth = responseEntity.getBody();
                if (alionzOauth != null) {
                    log.info("Alionz接口 : 登录成功\r\n");
                    alionzOauth.setRequestTime(System.currentTimeMillis());
                    redisTemplate.opsForValue().set(RedisConstants.ALIZON_AUTH, JsonUtils.toString(alionzOauth)
                            , 6, TimeUnit.DAYS);
                    return alionzOauth;
                }
            }
        } catch (Exception exp) {
            log.error("Alionz接口 : 登录失败 {}\r\n exception: ", exp.getMessage(), exp);
        }
        return null;
    }

    private AlionzOauth refreshToken(AlionzOauth alionzOauth) {
        if (alionzOauth == null) {
            return null;
        }
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "Bearer " + alionzOauth.getAccessToken());
        headers.add("refresh-token", alionzOauth.getRefreshToken());
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(params, headers);
        try {
            ResponseEntity<AlionzOauth> responseEntity = restTemplate.postForEntity(prop.getAlionzUrl() + "v0/proxy_oauth2/token", requestEntity, AlionzOauth.class);
            if (responseEntity.getStatusCode().is2xxSuccessful()) {
                alionzOauth = responseEntity.getBody();
                if (alionzOauth != null) {
                    log.info("Alionz接口 : 刷新Token成功\r\n");
                    alionzOauth.setRequestTime(System.currentTimeMillis());
                    redisTemplate.opsForValue().set(RedisConstants.ALIZON_AUTH, JsonUtils.toString(alionzOauth)
                            , 6, TimeUnit.DAYS);
                    return alionzOauth;
                }
            }
        } catch (Exception exp) {
            log.error("Alionz接口 : 刷新Token失败 {}\r\n exception: ", exp.getMessage(), exp);
        }
        return null;
    }
}


