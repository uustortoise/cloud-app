package com.hotel.manage.chat.service;

import com.hotel.manage.chat.mapper.ChatSessionMapper;
import com.hotel.manage.chat.mq.ChatSummaryMqProducer;
import com.hotel.model.chat.ChatSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatSummaryRetryService {

    private final ChatSessionMapper chatSessionMapper;
    private final ChatSummaryMqProducer chatSummaryMqProducer;

    /**
     * sessionId -> 下次允许重试时间
     */
    private static final ConcurrentHashMap<Long, Long> RETRY_BACKOFF = new ConcurrentHashMap<>();

    private static final long RETRY_BACKOFF_MS = TimeUnit.MINUTES.toMillis(10);

    public void retryIfPossible(Long sessionId) {

        if (sessionId == null) return;

        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session == null) {
            return;
        }

        // 退避判断
        long now = System.currentTimeMillis();
        Long nextAllowed = RETRY_BACKOFF.get(sessionId);
        if (nextAllowed != null && nextAllowed > now) {
            return;
        }

        // 重新投递 summary MQ（走正常合并 / 去重逻辑）
        chatSummaryMqProducer.send(sessionId);

        // 更新退避时间
        RETRY_BACKOFF.put(sessionId, now + RETRY_BACKOFF_MS);

        log.info("retry summary from dead-letter, sessionId={}", sessionId);
    }
}
