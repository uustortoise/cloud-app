package com.hotel.manage.user.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.model.dto.IcopeRangeStat;
import com.hotel.model.user.DayIcope;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Mapper
public interface DayIcopeMapper extends BaseMapper<DayIcope> {

    Map<String, Object> selectAvgIcopeByGroupAndTimeRange(
            @Param("groupId") Integer groupId,
            @Param("startTime") Date startTime,
            @Param("endTime") Date endTime
    );

    List<DayIcope> selectStepAvg(
            @Param("groupId") Integer groupId,
            @Param("startTime") Date startTime,
            @Param("endTime") Date endTime,
            @Param("step") int step
    );

    IcopeRangeStat selectRangeMinMax(@Param("days") int days);

}
