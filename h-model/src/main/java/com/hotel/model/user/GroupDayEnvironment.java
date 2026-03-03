package com.hotel.model.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
@TableName(value = "group_day_environment", keepGlobalPrefix = true)
public class GroupDayEnvironment {
    @TableId(type = IdType.AUTO)
    private Integer id;  // 主键id
    private Integer groupId;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX", timezone = "Asia/Shanghai")
    private Date date;
    @TableField("t_501")
    private Float t501;
    @TableField("t_201")
    private Float t201;
    @TableField("t_904")
    private Float t904;
    @TableField("t_101")
    private Float t101;
    @TableField("t_701")
    private Float t701;
}


