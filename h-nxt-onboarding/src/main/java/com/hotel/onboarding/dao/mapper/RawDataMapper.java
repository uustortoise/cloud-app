package com.hotel.onboarding.dao.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.model.nxt.RawData;
import org.apache.ibatis.annotations.Mapper;

@Mapper
@DS("clickhouse")
public interface RawDataMapper extends BaseMapper<RawData> {
    int insertSelective(RawData rawData);
}
