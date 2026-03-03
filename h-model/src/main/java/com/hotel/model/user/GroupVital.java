package com.hotel.model.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 生命体征结果表
 */
@Data
@TableName(value = "group_vital", keepGlobalPrefix = true)
public class GroupVital {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 分组ID
     */
    private Long groupId;

    /**
     * 渠道 / 设备类型
     */
    private Integer channel;

    /**
     * 心率(bpm)
     */
    private Integer heartRate;

    /**
     * 血氧饱和度(%)
     */
    private Integer spo2;

    /**
     * 呼吸率(次/分)
     */
    private Integer respiration;

    /**
     * HRV(ms)
     */
    private Integer hrv;

    /**
     * 收缩压(mmHg)
     */
    private Integer systolic;

    /**
     * 舒张压(mmHg)
     */
    private Integer diastolic;

    /**
     * 数据时间
     */
    private Date date;
}
