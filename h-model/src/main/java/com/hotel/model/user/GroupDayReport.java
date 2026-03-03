package com.hotel.model.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@TableName(value = "group_day_report", keepGlobalPrefix = true)
public class GroupDayReport {
    @TableId(type = IdType.AUTO)
    private Integer id;  // 主键id
    private Integer groupId;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX", timezone = "Asia/Shanghai")
    private Date date;
    private Integer motionCount;
    private Integer motionInHomeCount;
    private Integer homeCount;
    private Integer outCount;
    private Integer outTime;
    private Integer livingCount;
    private Integer bedCount;
    private Integer toiletCount;
    private Integer toiletUseCount;
    private Integer kitchenCount;
    private Integer showerCount;
    private Integer lastLocation;
    private Integer sleepTime;
    private Integer sleepDeep;
    private Integer sleepLight;
    private Integer sleepBad;
    private Integer sleepWakeCount;
    private Integer sleepCycleCount;
    private Integer sleepToiletCount;
    private Integer sleepToiletLightCount;
    private Integer sleepLivingCount;
    private Integer sleepKitchenCount;
    private Integer co2;
    private Integer temperature;
    private Integer humidity;
    private Integer light;
    private Integer sound;
    private Integer sleepMain;
    private Integer sleepNap;
    private Integer sleepMainTime;
    private Integer sleepNapTime;
    private Integer sleepMainDangerMorning;
    private Integer sleepMainQuality;
    private Integer sleepEndType;
    private Integer dayCookMark;
    private String info;
}


