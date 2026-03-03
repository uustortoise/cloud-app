package com.hotel.manage.user.controller;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.hotel.api.user.NotifyControllerApi;
import com.hotel.manage.user.service.UserService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.result.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Slf4j
@RestController
public class NotifyController implements NotifyControllerApi {

    @Autowired
    private UserService userService;

    @Override
    @PostMapping("/notify")
    public ResponseResult<Object> notify(HttpServletRequest request, Map<String, Object> map) {
        String authentication = request.getHeader("Authorization");
        if (StringUtils.isBlank(authentication)) {
            return new ResponseResult<>(CommonCode.NO_ACCESS);
        }
        Object type = map.get("type");
        Object title = map.get("title");
        Object content = map.get("content");
        Object hotelId = map.get("hotel_id");
        if (type == null || title == null || content == null || hotelId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return userService.notify(map);
    }

}
