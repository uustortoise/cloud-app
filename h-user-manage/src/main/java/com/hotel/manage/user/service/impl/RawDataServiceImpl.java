package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.manage.user.dao.mapper.RawDataMapper;
import com.hotel.manage.user.service.RawDataService;
import com.hotel.model.nxt.RawData;
import com.hotel.model.nxt.RawDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Device;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.ResultHandler;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RawDataServiceImpl extends ServiceImpl<RawDataMapper, RawData> implements RawDataService {

    @Override
    public ResponseResult<QueryResult<RawData>> queryList(Integer pageNum, Integer size, RawDataSearch rawDataSearch) {
        QueryResult<RawData> queryResult = new QueryResult<>();
        if (size <= 0) {
            List<RawData> list = selectByRawDataSearch(rawDataSearch, -1);
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<RawData> page = PageHelper.startPage(pageNum, size)) {
                List<RawData> list = selectByRawDataSearch(rawDataSearch, -1);
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @Override
    public List<RawData> selectByRawDataSearch(RawDataSearch rawDataSearch, int maxSize) {
        QueryWrapper<RawData> queryWrapper = getRawDataQueryWrapper(rawDataSearch, maxSize);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public void selectByRawDataSearch(RawDataSearch rawDataSearch, int maxSize, ResultHandler<RawData> handler) {
        QueryWrapper<RawData> queryWrapper = getRawDataQueryWrapper(rawDataSearch, maxSize);
        baseMapper.selectList(queryWrapper, handler);
    }

    @Override
    public ResponseResult<Object> addRawData(RawData rawData) {
        if (baseMapper.insertSelective(rawData) > 0) {
            return new ResponseResult<>(CommonCode.SUCCESS);
        }
        return new ResponseResult<>(CommonCode.FAIL);
    }

    @Override
    public ResponseResult<Object> updateRawData(RawData rawData) {
        return new ResponseResult<>(CommonCode.NOT_SUPPORT);
    }

    @Override
    public ResponseResult<Object> deleteRawData(RawData rawData) {
        return new ResponseResult<>(CommonCode.NOT_SUPPORT);
    }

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
    public List<RawData> getDeviceAvgValueForTime(List<Device> devices, List<Integer> type, String minTime, String maxTime) {
        if (devices == null) {
            devices = new ArrayList<>();
        }
        if (minTime != null && minTime.equals(maxTime)) {
            maxTime = null;
        }
        return baseMapper.getDeviceAvgValueForTime(devices.stream().map(Device::getDeviceId).collect(Collectors.toList()), type, minTime, maxTime);
    }

    @Override
    public List<RawData> getDeviceHourMaxValueForTime(List<Device> devices, List<Integer> types, String minTime, String maxTime) {
        if (devices == null) {
            devices = new ArrayList<>();
        }
        List<String> deviceIds = devices.stream().map(Device::getDeviceId).collect(Collectors.toList());
        return baseMapper.getDeviceHourMaxValueForTime(deviceIds, types, minTime, maxTime);
    }

    @NotNull
    private QueryWrapper<RawData> getRawDataQueryWrapper(RawDataSearch rawDataSearch, int maxSize) {
        QueryWrapper<RawData> queryWrapper = Wrappers.query();

        queryWrapper.orderByDesc("time");

        if (rawDataSearch != null) {
            Set<String> deviceIds = new HashSet<>();

            if (rawDataSearch.getDeviceList() != null && !rawDataSearch.getDeviceList().isEmpty()) {
                deviceIds.addAll(rawDataSearch.getDeviceList().stream().map(Device::getDeviceId).collect(Collectors.toList()));
            }

            if (!StringUtils.isEmpty(rawDataSearch.getDeviceId()) && deviceIds.isEmpty()) {
                deviceIds.add(rawDataSearch.getDeviceId());
            }

            if (!deviceIds.isEmpty()) {
                queryWrapper.in("device_id", deviceIds);
            }
            if (rawDataSearch.getType() != null && !rawDataSearch.getType().isEmpty()) {
                queryWrapper.in("type", rawDataSearch.getType());
            }
            if (rawDataSearch.getValue() != null) {
                queryWrapper.eq("value", rawDataSearch.getValue());
            }
            if (rawDataSearch.getStartTime() != null) {
                queryWrapper.ge("time", rawDataSearch.getStartTime());
            }
            if (rawDataSearch.getEndTime() != null) {
                queryWrapper.le("time", rawDataSearch.getEndTime());
            }
        }

        if (maxSize > 0) {
            queryWrapper.last("limit " + maxSize + " by time");
        }
        return queryWrapper;
    }


}
