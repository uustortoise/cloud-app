package com.hotel.manage.chat.mq.msg;

import lombok.Data;

import java.io.Serializable;

/**
 * Chat Summary 异步任务 MQ 消息
 * <p>
 * 请求对某个 session 执行一次「尝试摘要」
 * 是否真正生成 summary，由 ChatSummaryService 内部判断
 */
@Data
public class ChatSummaryMqMsg implements Serializable {

    /**
     * 会话ID
     */
    private Long sessionId;

    /**
     * 消息追踪ID，用于日志 / 排查 / 幂等
     * 可为空
     */
    private String traceId;
}
