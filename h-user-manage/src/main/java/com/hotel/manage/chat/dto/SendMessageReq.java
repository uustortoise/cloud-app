package com.hotel.manage.chat.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 发送聊天消息请求
 */
@Data
@ApiModel(description = "发送聊天消息请求")
public class SendMessageReq implements Serializable {
    private Long sessionId;
    private String content;
    private String systemPrompt;
    private Long retryAssistantId;
    private Boolean renew;
}
