package com.hotel.onboarding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.nxt.RawData;

import java.sql.SQLException;
import java.util.Collection;

public interface RawDataService extends IService<RawData> {
    int insertSelective(RawData rawData);

    void saveAll(Collection<RawData> list, int batchSize) throws SQLException;
}
