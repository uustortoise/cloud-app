package com.hotel.manage.chat.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.common.constants.MQConstants;
import com.hotel.manage.chat.mq.msg.ChatSummaryMqMsg;
import com.hotel.manage.chat.service.ChatSummaryRetryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatSummaryDeadConsumer {

    private final ObjectMapper objectMapper;
    private final ChatSummaryRetryService retryService;

    @RabbitListener(queues = MQConstants.Queue.Q_CHAT_SUMMARY_DEAD)
    public void handle(Message message) {
        try {
            ChatSummaryMqMsg msg =
                    objectMapper.readValue(message.getBody(), ChatSummaryMqMsg.class);
            retryService.retryIfPossible(msg.getSessionId());
        } catch (Exception e) {
            log.error("consume summary dead-letter failed", e);
        }
    }
}
