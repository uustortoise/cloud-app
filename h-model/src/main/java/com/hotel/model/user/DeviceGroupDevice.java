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
@TableName(value = "device_group_device", keepGlobalPrefix = true)
public class DeviceGroupDevice {
    @TableId(type = IdType.AUTO)
    private Integer id;  // 主键id
    private Integer groupId; // 分组ID
    private Integer deviceId; // 设备ID
    private Date createDate;   // 创建时间
}

