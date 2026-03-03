package com.hotel.model.nxt;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.baomidou.mybatisplus.annotation.TableField;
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
@TableName(value = "nxt_rawdata", keepGlobalPrefix = true)
public class RawData {
    @Excel(name = "deviceId", width = 30)
    private String deviceId; // 设备ID
    @Excel(name = "value", type = 10, width = 30)
    private Float value;    // 数值
    @TableField(exist = false)
    private Float lastValue;
    @Excel(name = "type", type = 10, width = 30)
    private Integer type;    // 类型
    @Excel(name = "time", width = 30, exportFormat = "yyyy-MM-dd HH:mm:ss")
    private Date time;   // 创建时间
}

