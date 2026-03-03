package com.hotel.manage.user.controller;

import com.hotel.api.user.HotelProxyControllerApi;
import com.hotel.common.utils.ProxyHttpUtil;
import com.hotel.manage.config.ApiProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import java.net.URISyntaxException;

@RestController
@RequestMapping("/hotelApi")
@Slf4j
public class HotelProxyController implements HotelProxyControllerApi {

    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private ApiProperties prop;

    @RequestMapping("/**")
    public ResponseEntity<byte[]> handleRequest(HttpServletRequest request, @RequestBody(required = false) byte[] body) throws URISyntaxException {
        String path = request.getRequestURI();
        path = path.substring(request.getContextPath().length() + "/hotelApi/".length());
        MultiValueMap<String, String> header = new LinkedMultiValueMap<>();
        header.add("Authorization", prop.getHotelToken());
        return ProxyHttpUtil.handleRequest(prop.getHotelUrl(), path, header, restTemplate, request, body);
    }

}


