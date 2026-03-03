package com.hotel.manage.user.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.nxt.RawData;
import com.hotel.model.nxt.RawDataSearch;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Device;
import org.apache.ibatis.session.ResultHandler;

import java.util.List;

@DS("clickhouse")
public interface RawDataService extends IService<RawData> {
    ResponseResult<QueryResult<RawData>> queryList(Integer pageNum, Integer size, RawDataSearch rawData);

    List<RawData> selectByRawDataSearch(RawDataSearch rawDataSearch, int maxSize);

    void selectByRawDataSearch(RawDataSearch rawDataSearch, int maxSize, ResultHandler<RawData> handler);

    ResponseResult<Object> addRawData(RawData rawData);

    ResponseResult<Object> updateRawData(RawData rawData);

    ResponseResult<Object> deleteRawData(RawData rawData);

    List<RawData> getDeviceMaxValueForTime(List<Device> devices, String minTime, String maxTime);

    List<RawData> getDeviceMaxValueForTime(List<Device> devices, List<Integer> types, String minTime, String maxTime);

    List<RawData> getDeviceAvgValueForTime(List<Device> devices, List<Integer> types, String minTime, String maxTime);

    List<RawData> getDeviceHourMaxValueForTime(List<Device> devices, List<Integer> types, String minTime, String maxTime);
}
