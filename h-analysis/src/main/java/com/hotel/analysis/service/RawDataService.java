package com.hotel.analysis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.nxt.RawData;
import com.hotel.model.user.Device;

import java.util.Date;
import java.util.List;

public interface RawDataService extends IService<RawData> {

    List<RawData> getDeviceMaxValueForTime(List<Device> devices, String minTime, String maxTime);

    List<RawData> getDeviceMaxValueForTime(List<Device> devices, List<Integer> types, String minTime, String maxTime);

    List<RawData> getLastValueForTime(List<Device> devices, String minTime, String maxTime);

    List<RawData> getDeviceAvgValueForTime(List<Device> devices, List<Integer> types, String minTime, String maxTime);

    List<RawData> getDeviceHourMaxValueForTime(List<Device> devices, List<Integer> types, String minTime, String maxTime);

    List<RawData> getDeviceHourAvgValueForTime(List<Device> devices, List<Integer> types, String minTime, String maxTime);
}
