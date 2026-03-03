package com.hotel.analysis.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.RawDataMapper;
import com.hotel.analysis.service.RawDataService;
import com.hotel.model.nxt.RawData;
import com.hotel.model.user.Device;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@DS("clickhouse")
public class RawDataServiceImpl extends ServiceImpl<RawDataMapper, RawData> implements RawDataService {
    @Override
    public List<RawData> getDeviceMaxValueForTime(List<Device> devices, String minTime, String maxTime) {
        return getDeviceMaxValueForTime(devices, null, minTime, maxTime);
    }

    @Override
    public List<RawData> getDeviceMaxValueForTime(List<Device> devices, List<Integer> types, String minTime, String maxTime) {
        List<String> deviceIds = devices.stream().map(Device::getDeviceId).collect(Collectors.toList());
        if (minTime != null && minTime.equals(maxTime)) {
            maxTime = null;
        }
        return baseMapper.getDeviceMaxValueForTime(deviceIds, types, minTime, maxTime);
    }

    @Override
    public List<RawData> getLastValueForTime(List<Device> devices, String minTime, String maxTime) {
        List<String> deviceIds = devices.stream().map(Device::getDeviceId).collect(Collectors.toList());
        return baseMapper.getDeviceLastValueForTime(deviceIds, minTime, maxTime);
    }

    @Override
    public List<RawData> getDeviceAvgValueForTime(List<Device> devices, List<Integer> types, String minTime, String maxTime) {
        if (devices == null) {
            devices = new ArrayList<>();
        }
        List<String> deviceIds = devices.stream().map(Device::getDeviceId).collect(Collectors.toList());
        return baseMapper.getDeviceAvgValueForTime(deviceIds, types, minTime, maxTime);
    }

    @Override
    public List<RawData> getDeviceHourMaxValueForTime(List<Device> devices, List<Integer> types, String minTime, String maxTime) {
        if (devices == null) {
            devices = new ArrayList<>();
        }
        List<String> deviceIds = devices.stream().map(Device::getDeviceId).collect(Collectors.toList());
        return baseMapper.getDeviceHourMaxValueForTime(deviceIds, types, minTime, maxTime);
    }

    @Override
    public List<RawData> getDeviceHourAvgValueForTime(List<Device> devices, List<Integer> types, String minTime, String maxTime) {
        if (devices == null) {
            devices = new ArrayList<>();
        }
        List<String> deviceIds = devices.stream().map(Device::getDeviceId).collect(Collectors.toList());
        return baseMapper.getDeviceHourAvgValueForTime(deviceIds, types, minTime, maxTime);
    }

}
