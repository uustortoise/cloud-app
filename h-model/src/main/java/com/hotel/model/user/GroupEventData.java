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
@TableName(value = "group_event_data", keepGlobalPrefix = true)
public class GroupEventData {
    @TableId(type = IdType.AUTO)
    private Integer id;  // 主键id
    private Integer groupId;
    private String locationId;
    private Integer eventType;
    private Date time;
    private Date updateTime;
}


