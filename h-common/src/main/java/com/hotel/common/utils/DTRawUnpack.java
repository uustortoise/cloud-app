package com.hotel.common.utils;

import com.hotel.model.nxt.RawData;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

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
            for (int i = 0; i < count; i++) {
                int type = ((int) buffer.getShort()) & 0xffff;
                float value = buffer.getFloat();
                RawData rawData = new RawData();
                rawData.setDeviceId(deviceId);
                rawData.setTime(date);
                rawData.setType(type);
                rawData.setValue(value);
                rawDataList.add(rawData);
            }
        } catch (Exception ignore) {
        }
        return rawDataList;
    }

}
