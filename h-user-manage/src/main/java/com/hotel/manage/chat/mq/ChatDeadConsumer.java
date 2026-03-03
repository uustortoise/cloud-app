package com.hotel.manage.chat.mq;

import com.hotel.common.constants.MQConstants;
import com.hotel.manage.chat.mq.msg.ChatGenerateMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ChatDeadConsumer {

    @RabbitListener(queues = MQConstants.Queue.Q_CHAT_GENERATE_DEAD)
    public void handleDead(ChatGenerateMqMsg msg) {
        log.error("CHAT DEAD MESSAGE: sessionId={}, assistantMsgId={}",
                msg.getSessionId(), msg.getAssistantMsgId());
    }
}
