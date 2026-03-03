package com.hotel.onboarding.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.reflect.GenericTypeUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.clickhouse.data.ClickHouseWriter;
import com.clickhouse.data.format.BinaryStreamUtils;
import com.hotel.model.nxt.RawData;
import com.hotel.onboarding.dao.mapper.RawDataMapper;
import com.hotel.onboarding.service.RawDataService;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSession;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.ZoneId;
import java.util.Collection;
import java.util.TimeZone;

@Service
@Slf4j
@DS("clickhouse")
public class RawDataServiceImpl extends ServiceImpl<RawDataMapper, RawData> implements RawDataService {

    @Override
    public void saveAll(Collection<RawData> list, int batchSize) throws SQLException {
        Class<?> entityClass = GenericTypeUtils.resolveTypeArguments(this.getBaseMapper().getClass(), BaseMapper.class)[0];
        TableInfo tableInfo = TableInfoHelper.getTableInfo(entityClass);
        ZoneId zoneId = ZoneId.systemDefault();
        try (SqlSession sqlSession = getSqlSessionFactory().openSession();
             Connection con = sqlSession.getConnection();
             PreparedStatement ps = con.prepareStatement(String.format("insert into %s format RowBinary", tableInfo.getTableName()))) {
            ps.setObject(1, (ClickHouseWriter) output -> {
                for (RawData rawData : list) {
                    output.writeUnicodeString(rawData.getDeviceId());
                    BinaryStreamUtils.writeFloat32(output, rawData.getValue());
                    BinaryStreamUtils.writeInt32(output, rawData.getType());
                    BinaryStreamUtils.writeDateTime32(output,
                            rawData.getTime().toInstant().atZone(zoneId).toLocalDateTime(), TimeZone.getDefault());
                }
            });
            ps.executeUpdate();
        }
    }

    @Override
    public int insertSelective(RawData rawData) {
        return getBaseMapper().insertSelective(rawData);
    }

}
