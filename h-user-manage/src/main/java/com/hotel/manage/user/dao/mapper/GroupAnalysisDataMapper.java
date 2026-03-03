package com.hotel.manage.user.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.model.user.GroupEventData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface GroupAnalysisDataMapper extends BaseMapper<GroupEventData> {
    List<GroupEventData> getDayLocationCount(@Param("groupId") Integer groupId, @Param("minTime") Date minTime, @Param("maxTime") Date maxTime);

    int getGouOutCount(@Param("groupId") Integer groupId, @Param("minTime") Date minTime, @Param("maxTime") Date maxTime);
}
