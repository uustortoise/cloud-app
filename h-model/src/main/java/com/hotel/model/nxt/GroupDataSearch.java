package com.hotel.model.nxt;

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
public class GroupDataSearch {
    private Integer userId = null; //用户ID
    private Integer groupId; //分组ID
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;   // 开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;   // 结束时间
    private Integer level;   // 级别
    private Integer type;
    private Integer sessionId;
    private Integer channel;

    public GroupDataSearch(Integer userId, Integer groupId, Date startTime, Date endTime) {
        this.userId = userId;
        this.groupId = groupId;
        this.startTime = startTime;
        this.endTime = endTime;
    }

}

