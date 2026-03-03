package com.hotel.model.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@TableName(value = "group_day_index", keepGlobalPrefix = true)
public class GroupDayIndex {
    @TableId(type = IdType.AUTO)
    private Integer id;  // 主键id
    private Integer groupId;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX", timezone = "Asia/Shanghai")
    private Date date;
    @JsonProperty("iSleep")
    private Integer iSleep;
    @JsonProperty("iMotion")
    private Integer iMotion;
    @JsonProperty("iToilet")
    private Integer iToilet;
    @JsonProperty("iEnvironment")
    private Integer iEnvironment;
}


