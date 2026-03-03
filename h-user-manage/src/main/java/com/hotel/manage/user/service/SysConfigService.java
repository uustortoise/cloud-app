package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.SysConfig;

import java.util.Map;

public interface SysConfigService extends IService<SysConfig> {

    String getValue(String key);

    void upsert(String key, String value, String remark);

    void preloadAllToRedis();

    Map<String, String> getValues(Iterable<String> keys);
}