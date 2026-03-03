package com.hotel.manage.chat.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.common.constants.MQConstants;
import com.hotel.manage.chat.mq.msg.ChatGenerateMqMsg;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatMqProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public void sendGenerate(Long sessionId, Long assistantMsgId) {
        try {
            ChatGenerateMqMsg payload = new ChatGenerateMqMsg();
            payload.setSessionId(sessionId);
            payload.setAssistantMsgId(assistantMsgId);

            byte[] body = objectMapper.writeValueAsBytes(payload);

            MessageProperties props = new MessageProperties();
            props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
            props.setContentEncoding("utf-8");

            Message message = new Message(body, props);
            rabbitTemplate.send(
                    MQConstants.Exchange.EX_CHAT_MESSAGE,
                    MQConstants.RoutingKey.RK_CHAT_GENERATE,
                    message
            );
        } catch (Exception e) {
            throw new RuntimeException("send chat mq failed", e);
        }
    }

}
