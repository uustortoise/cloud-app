package com.hotel.manage.user.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.model.user.Survey;
import com.hotel.model.user.SurveySummary;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SurveySummaryMapper extends BaseMapper<SurveySummary> {
}
