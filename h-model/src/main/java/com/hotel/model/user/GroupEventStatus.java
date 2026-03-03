package com.hotel.model.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hotel.model.EventMeta;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@TableName(value = "group_event_status", keepGlobalPrefix = true)
public class GroupEventStatus {
    @TableId(type = IdType.AUTO)
    private Integer id;  // 主键id
    private Integer groupId;
    private Integer eventType;
    private String metaData;
    private Integer status;
    private Date startTime;
    private Date endTime;
    private Date updateTime;
    @TableField(exist = false)
    private EventMeta eventMetaData;
}


