package com.hotel.model.nxt;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hotel.model.user.Device;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class RawDataSearch {
    private String deviceId; // 设备ID
    private Integer groupId; //分组ID
    private Float value;    // 数值
    private List<Integer> type;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;   // 开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;   // 结束时间
    List<Device> deviceList; //搜索的Id访问
}

