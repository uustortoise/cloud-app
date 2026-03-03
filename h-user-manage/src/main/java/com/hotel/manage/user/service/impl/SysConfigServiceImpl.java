package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.manage.user.dao.mapper.SysConfigMapper;
import com.hotel.manage.user.service.SysConfigService;
import com.hotel.model.SysConfigRedisKeys;
import com.hotel.model.user.SysConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig>
        implements SysConfigService {

    private final StringRedisTemplate redisTemplate;

    @Override
    public String getValue(String key) {
        if (key == null) return null;

        String rKey = SysConfigRedisKeys.key(key);

        String cached = redisTemplate.opsForValue().get(rKey);
        if (cached != null) {
            return cached;
        }

        SysConfig config = this.getById(key);
        if (config == null) {
            return null;
        }
        redisTemplate.opsForValue().set(rKey, config.getConfigValue());
        return config.getConfigValue();
    }

    @Override
    public Map<String, String> getValues(Iterable<String> keys) {
        Map<String, String> result = new HashMap<>();
        if (keys == null) return result;

        for (String key : keys) {
            String val = getValue(key);
            if (val != null) {
                result.put(key, val);
            }
        }
        return result;
    }

    @Override
    public void upsert(String key, String value, String remark) {
        LambdaQueryWrapper<SysConfig> qw =
                new LambdaQueryWrapper<SysConfig>()
                        .eq(SysConfig::getConfigKey, key)
                        .last("limit 1");
        SysConfig exist = this.getOne(qw);
        Date now = new Date();
        if (exist == null) {
            SysConfig cfg = new SysConfig();
            cfg.setConfigKey(key);
            cfg.setConfigValue(value);
            cfg.setRemark(remark);
            cfg.setUpdateTime(now);
            this.save(cfg);
        } else {
            boolean changed = false;
            if (value != null) {
                exist.setConfigValue(value);
                changed = true;
            }
            if (remark != null) {
                exist.setRemark(remark);
                changed = true;
            }
            if (changed) {
                exist.setUpdateTime(now);
                this.updateById(exist);
            }
        }
        if (value != null) {
            redisTemplate.opsForValue().set(SysConfigRedisKeys.key(key), value);
        }
    }

    @Override
    public void preloadAllToRedis() {
        List<SysConfig> list = this.list();
        if (list == null || list.isEmpty()) return;

        for (SysConfig c : list) {
            if (c.getConfigKey() != null && c.getConfigValue() != null) {
                redisTemplate.opsForValue().set(
                        SysConfigRedisKeys.key(c.getConfigKey()),
                        c.getConfigValue()
                );
            }
        }
    }
}
