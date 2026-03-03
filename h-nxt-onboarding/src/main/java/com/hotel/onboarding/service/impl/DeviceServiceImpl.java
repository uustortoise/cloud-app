package com.hotel.onboarding.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.common.constants.RedisConstants;
import com.hotel.model.user.Device;
import com.hotel.onboarding.dao.mapper.DeviceMapper;
import com.hotel.onboarding.service.DeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

@Service
@Slf4j
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements DeviceService {

    @Autowired
    private RedisTemplate<String, String> restTemplate;
    private Set<String> deviceIdSet = new HashSet<>();

    @PostConstruct
    void init() {
        loadDataForDb();
    }

    @Override
    public void addDeviceIfNotExist(String deviceId) {
        try {
            if (!deviceIdSet.contains(deviceId)) {
                if (Boolean.TRUE.equals(restTemplate.opsForSet().isMember(RedisConstants.DEVICE_SET, deviceId))) {
                    deviceIdSet.add(deviceId);
                } else {
                    restTemplate.opsForSet().add(RedisConstants.DEVICE_SET, deviceId);
                    addDeviceToDb(deviceId);
                }
            }
        } catch (Exception e) {
            log.error("DeviceServiceImpl addDeviceIfNotExist Error", e);
            addDeviceToDb(deviceId);
        }
    }

    private void addDeviceToDb(String deviceId) {
        try {
            deviceIdSet.add(deviceId);
            Device device = new Device();
            device.setDeviceId(deviceId);
            getBaseMapper().insert(device);
        } catch (Exception ignore) {  //忽略，可能插入失败
        }
    }

    private void loadDataForDb() {
        deviceIdSet.clear();
        try {
            list().forEach(device -> deviceIdSet.add(device.getDeviceId()));
            try {
                if (!deviceIdSet.isEmpty())
                    restTemplate.opsForSet().add(RedisConstants.DEVICE_SET, deviceIdSet.toArray(new String[0]));
            } catch (Exception ignore) {
            }
        } catch (Exception e) {
            log.error("DeviceServiceImpl loadDeviceIdForDb Error", e);
        }
    }

}
