package com.hotel.manage.user.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.hotel.common.MutablePair;
import com.hotel.common.utils.JsonUtils;
import com.hotel.common.utils.TimeUtils;
import com.hotel.manage.user.service.*;
import com.hotel.model.nxt.RawData;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.*;
import com.hotel.model.user.analysis.RoomType;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.TextUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

@Service
@Slf4j
public class ReportServiceImpl implements ReportService {

    @Autowired
    private DeviceGroupService deviceGroupService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private RawDataService rawDataService;

    @Override
    public ResponseResult<Object> getReport(Integer groupId, Date date) {
        DeviceGroup deviceGroup = deviceGroupService.getById(groupId);
        if (deviceGroup == null || TextUtils.isBlank(deviceGroup.getConfig())) {
            return new ResponseResult<>(CommonCode.DATE_NOT_EXIST);
        }
        GroupConfig groupConfig;
        try {
            groupConfig = JsonUtils.toBean(deviceGroup.getConfig(), GroupConfig.class);
        } catch (JsonProcessingException e) {
            return new ResponseResult<>(CommonCode.FAIL);
        }
        List<Device> groupDevices = deviceService.selectByDeviceGroupId(groupId);  //查询组内设备数
        if (groupDevices == null || groupDevices.isEmpty()) {
            return new ResponseResult<>(CommonCode.DATE_NOT_EXIST);
        }
//        Calendar endCalendar = Calendar.getInstance();
//        endCalendar.setTime(date);
//        endCalendar.add(Calendar.DATE, 1);

        JSONObject jsonObject = new JSONObject();
//        jsonObject.put("motion_index", motionIndex);
//        jsonObject.put("home_time_percent", (1440f - outTime) / 1440 * 100);
//        jsonObject.put("outing_index", outCount);
//        jsonObject.put("sleep_data", JSONObject.parse(JsonUtils.toString(sleepTime)));
//        jsonObject.put("toilet_usage_data", JSONObject.parse(JsonUtils.toString(reportToilets)));
//        jsonObject.put("toilet_usage_count", toiletCount);
//        jsonObject.put("toilet_usage_index", toiletCount / 10f);
//        jsonObject.put("shower_data", JSONObject.parse(JsonUtils.toString(showerTime)));
//        jsonObject.put("kitchen_use_data", JSONObject.parse(JsonUtils.toString(reportKitchens)));
//        jsonObject.put("kitchen_use_count", kitchenCount);
        return new ResponseResult<>(CommonCode.SUCCESS, jsonObject);
    }

    @Override
    public ResponseResult<Object> getMoldRisk(Integer groupId, Date time) {
        JSONArray jsonArray = new JSONArray();
        ArrayList<Integer> types = new ArrayList<>();
        types.add(501);
        types.add(201);
        types.add(904);
        types.add(101);
        List<Device> devices = deviceService.selectByDeviceGroupId(groupId);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(time);
        calendar.add(Calendar.HOUR_OF_DAY, -12);
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String startTime = formatter.format(calendar.getTime());
        String endTime = formatter.format(time);
        List<RawData> rawDataList = rawDataService.getDeviceAvgValueForTime(devices, types, startTime, endTime);
        HashMap<String, HashMap<Integer, Float>> deviceAvgData = new HashMap<>();
        for (RawData rawData : rawDataList) {
            HashMap<Integer, Float> tValue = deviceAvgData.getOrDefault(rawData.getDeviceId(), new HashMap<>());
            tValue.put(rawData.getType(), rawData.getValue());
            deviceAvgData.put(rawData.getDeviceId(), tValue);
        }
        for (Map.Entry<String, HashMap<Integer, Float>> entry : deviceAvgData.entrySet()) {

            float MRI = 0;
            float rh = entry.getValue().getOrDefault(201, 0f) * 100; //温度
            if (rh >= 0.4 && rh <= 0.6) {
                MRI += (rh - 0.4f) / 0.2f;
            } else if (rh > 0.6) {
                MRI += 1;
            }

            float temperature = entry.getValue().getOrDefault(501, 0f); //温度
            if (temperature >= 15 && temperature < 20) {
                MRI += (temperature - 15) / 5;
            } else if (temperature >= 20 && temperature <= 30) {
                MRI += 1;
            } else if (rh > 30) {
                MRI += (35 - Math.min(35, temperature)) / 5;
            }

            float co2 = entry.getValue().getOrDefault(101, 0f); //二氧化碳
            if (co2 >= 400 && co2 <= 600) {
                MRI += (co2 - 400) / 200;
            } else if (co2 > 600) {
                MRI += 1;
            }

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("device_id", entry.getKey());
            jsonObject.put("MRI", MRI);
            jsonArray.add(jsonObject);
        }
        return new ResponseResult<>(CommonCode.SUCCESS, jsonArray);
    }

}
