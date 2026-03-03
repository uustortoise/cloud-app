package com.hotel.model.chat;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName(value = "chat_message", keepGlobalPrefix = true)
public class ChatMessage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long sessionId;
    private Integer seq;
    private String role;
    private String content;
    private String status;
    private String errorMsg;
    private Integer tokensIn;
    private Integer tokensOut;
    private Date createdAt;
}
