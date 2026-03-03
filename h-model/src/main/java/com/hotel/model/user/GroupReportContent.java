package com.hotel.model.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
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
@TableName(value = "group_report_content", keepGlobalPrefix = true)
public class GroupReportContent {

    @TableId(type = IdType.AUTO)
    private Integer id; // 主键id

    private Integer groupId; // 分组ID

    /**
     * 报告类型: 1=日报, 2=周报, 3=月报
     */
    private Byte reportType;

    /**
     * 报告日期（只到天）
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date reportDate;

    /**
     * 报告简介
     */
    private String summary;

    /**
     * 报告内容(200字)
     */
    private String content;
}
