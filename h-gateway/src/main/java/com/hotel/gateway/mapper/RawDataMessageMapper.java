package com.hotel.gateway.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.model.nxt.RawData;
import com.hotel.model.nxt.RawDataMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RawDataMessageMapper extends BaseMapper<RawDataMessage> {
}
