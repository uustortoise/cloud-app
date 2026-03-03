package com.hotel.model.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class DeviceAnalysisData {
    private Date time;
    String deviceId;
    private Integer type;// 类型
}
