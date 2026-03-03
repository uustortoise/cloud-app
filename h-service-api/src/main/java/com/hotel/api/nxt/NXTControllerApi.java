package com.hotel.api.nxt;

import com.hotel.model.response.result.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.RequestBody;
import reactor.core.publisher.Mono;

@Api(tags = "NXT消息处理服务")
public interface NXTControllerApi {

    @ApiOperation(value = "写入数据")
    Mono<ResponseResult<Object>> write(ServerHttpRequest request);

    @ApiOperation(value = "写入数据")
    ResponseResult<Object> write2(ServerHttpRequest request, @RequestBody(required = false) byte[] body);

}
