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
@TableName(value = "notification_log", keepGlobalPrefix = true)
public class NotificationLog {
    @TableId(type = IdType.AUTO)
    private Integer id;  // 主键id
    private Integer userId;
    private Integer groupId;
    private Integer type;
    private Integer level;
    private String title;
    private String content;
    private Integer channel;
    private Integer status;
    private String failReason;
    private Date sentAt;
    private Date createdAt;
}


