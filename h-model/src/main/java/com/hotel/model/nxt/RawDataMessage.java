package com.hotel.model.nxt;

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
@TableName(value = "nxt_rawdata_message", keepGlobalPrefix = true)
public class RawDataMessage {
    @TableId(type = IdType.AUTO)
    private Long id;  // 主键id
    protected byte[] data; // 数据
    private Date time;   // 创建时间
}

