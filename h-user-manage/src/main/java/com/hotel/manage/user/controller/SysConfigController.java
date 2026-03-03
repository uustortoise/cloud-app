package com.hotel.manage.user.controller;

import com.hotel.manage.user.service.SysConfigService;
import com.hotel.model.dto.SysConfigUpsertReq;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.result.ResponseResult;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/sys/config")
@RequiredArgsConstructor
public class SysConfigController {

    private final SysConfigService sysConfigService;

    @PostMapping("/upsert")
    public ResponseResult<Void> upsert(@RequestBody SysConfigUpsertReq req) {
        if (req == null
                || StringUtils.isBlank(req.getConfigKey())) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }

        sysConfigService.upsert(
                req.getConfigKey().trim(),
                req.getConfigValue(),
                req.getRemark()
        );

        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @GetMapping("/get")
    public ResponseResult<Map<String, String>> get(@RequestParam String key) {
        if (StringUtils.isBlank(key)) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }

        String value = sysConfigService.getValue(key.trim());

        Map<String, String> result = new HashMap<>();
        result.put("key", key);
        result.put("value", value);

        return new ResponseResult<>(CommonCode.SUCCESS, result);
    }

    @PostMapping("/preload")
    public ResponseResult<Void> preload() {
        sysConfigService.preloadAllToRedis();
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

}
