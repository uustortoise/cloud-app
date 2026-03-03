package com.hotel.onboarding.common.utils;

import com.hotel.model.nxt.RawData;
import com.hotel.onboarding.config.NXTProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
@RestController
public class DTRawUnpack {

    public static List<RawData> unpack(Date date, byte[] data) {
        ArrayList<RawData> rawDataList = null;
        try {
            ByteBuffer buffer = ByteBuffer.wrap(data);
            buffer.order(ByteOrder.LITTLE_ENDIAN);
            byte[] bytes = new byte[13];
            buffer.get(bytes);  //UOID
            buffer.get(bytes);  //UDID
            String deviceId = new String(bytes, StandardCharsets.UTF_8).substring(0, 12);
            //Num of Measurement
            int count = ((int) buffer.getShort()) & 0xffff;
            rawDataList = new ArrayList<>(count);
            Set<Integer> checkTypeSet = NXTProperties.saveType;
            boolean needType = checkTypeSet != null && !checkTypeSet.isEmpty();
            for (int i = 0; i < count; i++) {
                int type = ((int) buffer.getShort()) & 0xffff;
                float value = buffer.getFloat();
                if (needType && !checkTypeSet.contains(type)) {
                    continue;
                }
                value = BigDecimal.valueOf(value).setScale(5, RoundingMode.HALF_UP).floatValue();
                RawData rawData = new RawData();
                rawData.setDeviceId(deviceId);
                rawData.setTime(date);
                rawData.setType(type);
                rawData.setValue(value);
                rawDataList.add(rawData);
            }
        } catch (Exception e) {
            log.error("DTRawUnpackErrorStart\ntime:{} body:{}\nDTRawUnpackErrorEnd", date.getTime()
                    , new String(Base64.getEncoder().encode(data)), e);
        }
        return rawDataList;
    }

}
