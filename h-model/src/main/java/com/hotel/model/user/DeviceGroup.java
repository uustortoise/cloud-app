package com.hotel.model.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@TableName(value = "device_group", keepGlobalPrefix = true)
public class DeviceGroup {
    @TableId(type = IdType.AUTO)
    private Integer id;  // 主键id
    private String name;         // 分组名称
    private String description;    // 描述
    private String config;       // 配置
    private Date createDate;   // 创建时间
    private Date updateDate;   // 更新时间
}

