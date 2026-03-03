package com.hotel.api.user;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletRequest;
import java.net.URISyntaxException;

@Api(tags = "代理服务")
public interface AlionzControllerApi {

    @ApiOperation(value = "接口转发")
    ResponseEntity<byte[]> handleRequest(HttpServletRequest request, @RequestBody(required = false) byte[] body) throws URISyntaxException;

}
