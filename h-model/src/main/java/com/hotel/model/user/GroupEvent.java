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
@TableName(value = "group_event", keepGlobalPrefix = true)
public class GroupEvent implements Cloneable {
    @TableId(type = IdType.AUTO)
    private Integer id;  // 主键id
    private Integer groupId;
    private Integer eventType;
    private Date startTime;
    private Date endTime;
    private String metaData;
    private Date updateTime;

    /**
     * 获取事件持续时间（分钟数）
     *
     * @return 持续时间（分钟），若时间无效则返回0
     */
    public int getDurationMinutes() {
        if (startTime == null || endTime == null) {
            return 0;
        }
        long diffMillis = endTime.getTime() - startTime.getTime();
        return (int) (diffMillis / 60000);
    }

    /**
     * 获取事件持续时间（小时数，保留小数）
     */
    public double getDurationHours() {
        if (startTime == null || endTime == null) {
            return 0.0;
        }
        long diffMillis = endTime.getTime() - startTime.getTime();
        return diffMillis / 3600000.0;
    }

    @Override
    public GroupEvent clone() {
        try {
            GroupEvent copy = (GroupEvent) super.clone();
            copy.startTime = (startTime == null) ? null : (Date) startTime.clone();
            copy.endTime = (endTime == null) ? null : (Date) endTime.clone();
            copy.updateTime = (updateTime == null) ? null : (Date) updateTime.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            return null;
        }
    }

}


