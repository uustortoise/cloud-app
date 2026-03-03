package com.hotel.manage.chat.mq.msg;

import lombok.Data;

import java.io.Serializable;

/**
 * 生成聊天回复的 MQ 消息（只传ID，不传上下文）
 */
@Data
public class ChatGenerateMqMsg implements Serializable {

    /**
     * 会话ID
     */
    private Long sessionId;

    /**
     * assistant 消息ID（用于定位占位消息并写回内容/状态）
     */
    private Long assistantMsgId;
}
