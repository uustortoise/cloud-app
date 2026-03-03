package com.hotel.manage.chat.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.common.constants.MQConstants;
import com.hotel.manage.chat.mq.msg.ChatSummaryMqMsg;
import com.hotel.manage.chat.service.ChatSummaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatSummaryConsumer {

    private final ObjectMapper objectMapper;
    private final ChatSummaryService chatSummaryService;

    private static final ConcurrentHashMap<Long, Boolean> RUNNING = new ConcurrentHashMap<>();

    @RabbitListener(queues = MQConstants.Queue.Q_CHAT_SUMMARY, concurrency = "1" , containerFactory = "chatSummaryFactory")
    public void handle(Message message) {
        ChatSummaryMqMsg msg;
        try {
            msg = objectMapper.readValue(message.getBody(), ChatSummaryMqMsg.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Long sessionId = msg.getSessionId();
        if (sessionId == null) return;

        // Consumer 去重：同一 session 同时只跑一个
        if (RUNNING.putIfAbsent(sessionId, Boolean.TRUE) != null) {
            return;
        }

        try {
            chatSummaryService.trySummarize(sessionId);
        } finally {
            RUNNING.remove(sessionId);
        }
    }
}
