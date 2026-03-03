package com.hotel.manage.user.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.model.nxt.RawData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RawDataMapper extends BaseMapper<RawData> {
    List<RawData> getDeviceMaxValueForTime(@Param("deviceIds") List<String> deviceIds, @Param("types") List<Integer> types, @Param("minTime") String minTime, @Param("maxTime") String maxTime);

    List<RawData> getDeviceAvgValueForTime(@Param("deviceIds") List<String> deviceIds, @Param("types") List<Integer> types, @Param("minTime") String minTime, @Param("maxTime") String maxTime);

    List<RawData> getDeviceHourMaxValueForTime(@Param("deviceIds") List<String> deviceIds, @Param("types") List<Integer> types, @Param("minTime") String minTime, @Param("maxTime") String maxTime);

    int insertSelective(RawData rawData);
}
