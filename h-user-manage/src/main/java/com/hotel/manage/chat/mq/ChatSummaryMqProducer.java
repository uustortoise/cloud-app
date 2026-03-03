package com.hotel.manage.chat.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.common.constants.MQConstants;
import com.hotel.manage.chat.mq.msg.ChatSummaryMqMsg;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class ChatSummaryMqProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    /**
     * sessionId -> next allowed send time (ms)
     */
    private static final ConcurrentHashMap<Long, Long> SEND_WINDOW = new ConcurrentHashMap<>();

    /**
     * 合并窗口（建议 10~30 秒）
     */
    private static final long MERGE_WINDOW_MS = TimeUnit.SECONDS.toMillis(20);

    public void send(Long sessionId) {
        long now = System.currentTimeMillis();
        Long nextAllowed = SEND_WINDOW.get(sessionId);
        if (nextAllowed != null && nextAllowed > now) {
            return;
        }
        // 设置下一次允许时间
        SEND_WINDOW.put(sessionId, now + MERGE_WINDOW_MS);
        try {
            ChatSummaryMqMsg msg = new ChatSummaryMqMsg();
            msg.setSessionId(sessionId);
            msg.setTraceId(UUID.randomUUID().toString());
            rabbitTemplate.convertAndSend(
                    MQConstants.Exchange.EX_CHAT_SUMMARY,
                    MQConstants.RoutingKey.RK_CHAT_SUMMARY,
                    objectMapper.writeValueAsBytes(msg)
            );
            log.debug("send summary mq, sessionId={}", sessionId);
        } catch (Exception e) {
            // 失败不影响主流程
            log.warn("send summary mq failed, sessionId={}", sessionId, e);
        }
    }
}
