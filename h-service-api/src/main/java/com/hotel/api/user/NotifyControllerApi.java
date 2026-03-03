package com.hotel.api.user;

import com.hotel.model.response.result.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Api(tags = "消息推送相关接口")
public interface NotifyControllerApi {

    @ApiOperation("推送消息")
    ResponseResult<Object> notify(HttpServletRequest request
            , @RequestBody Map<String, Object> map);

}
