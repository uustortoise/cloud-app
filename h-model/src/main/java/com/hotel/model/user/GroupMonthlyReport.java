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
@TableName(value = "group_monthly_report", keepGlobalPrefix = true)
public class GroupMonthlyReport {
    @TableId(type = IdType.AUTO)
    private Integer id;  // 主键id
    private Integer groupId;//设备ID
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX", timezone = "Asia/Shanghai")
    private Date date;   //报告日期
    private Integer homeMotionOkCount; //活动量合适
    private Integer homeMotionBedCount; //活动量不合适
    private Integer homeMaxLocation1;   //最活跃位置
    private Integer homeMaxLocation2;   //第二活跃位置
    private Integer sleepTimeMoreCount; //睡眠偏高天数
    private Integer sleepTimeLessCount; //睡眠偏低天数
    private Integer sleepTimeGoodCount; //睡眠合适天数
    private Integer sleepQualityWorstCount; //睡眠质量很差天数
    private Integer sleepQualityBedCount; //睡眠质量差天数
    private Integer sleepQualityNormalCount; //睡眠质量正常天数
    private Integer sleepQualityGoodCount; //睡眠质量很好天数
    private Integer sleepWakeupCount; //平均夜醒次数
    private Integer sleepToiletCount; //洗手间天数
    private Integer sleepToiletLightCount; //夜间洗手间天数
    private Integer sleepTypeLightCount;   //起床光照偏高天数
    private Integer morningCookCount;      //早餐天数
    private Integer afternoonCookCount;    //午餐天数
    private Integer nightCookCount;        //晚餐天数
    private Integer averageToiletCount;    //平均洗手间次数
    private Integer showerCount;           //洗澡天数
    private Integer goOutCount;            //外出天数
    private Integer averageOutTime;        //平均外出时间单位：小时
    private Integer sleepNapCount;         //午睡天数
    private Integer averageSleepNapTime;   //平均午睡时间单位：小时
}


