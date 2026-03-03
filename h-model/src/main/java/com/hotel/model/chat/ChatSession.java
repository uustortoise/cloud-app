package com.hotel.model.chat;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName(value = "chat_session", keepGlobalPrefix = true)
public class ChatSession {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer userId;
    private Integer channelId;
    private String title;
    private String model;
    private String systemPrompt;
    private String healthContext;
    private String summary;
    private Integer seq;
    private Integer summarySeq;
    private Integer summaryFailCount;
    private Date createdAt;
    private Date updatedAt;
}
