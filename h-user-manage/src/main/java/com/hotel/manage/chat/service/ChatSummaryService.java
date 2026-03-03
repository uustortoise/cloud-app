package com.hotel.manage.chat.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotel.common.constants.ChatConst;
import com.hotel.manage.chat.mapper.ChatMessageMapper;
import com.hotel.manage.chat.mapper.ChatSessionMapper;
import com.hotel.model.chat.ChatMessage;
import com.hotel.model.chat.ChatSession;
import io.github.pigmesh.ai.deepseek.core.DeepSeekClient;
import io.github.pigmesh.ai.deepseek.core.chat.ChatCompletionRequest;
import io.github.pigmesh.ai.deepseek.core.chat.ChatCompletionResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatSummaryService {

    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final ChatSummaryTriggerService chatSummaryTriggerService;
    private final DeepSeekClient deepSeekClient;

    // ====== 配置 ======
    private static final int MAX_SUMMARY_FAIL = 3;
    private static final long BACKOFF_MS = TimeUnit.MINUTES.toMillis(10);

    /**
     * sessionId -> 下次允许 summary 的时间
     */
    private static final ConcurrentHashMap<Long, Long> BACKOFF = new ConcurrentHashMap<>();

    /**
     * 对外入口（被 MQ Consumer 调用）
     */
    @Transactional
    public void trySummarize(Long sessionId) {

        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session == null) return;

        int failCount = session.getSummaryFailCount() == null
                ? 0 : session.getSummaryFailCount();

        // 失败次数上限
        if (failCount >= MAX_SUMMARY_FAIL) {
            log.warn("summary disabled by failCount, sessionId={}, failCount={}",
                    sessionId, failCount);
            return;
        }

        // 退避窗口
        Long nextAllowed = BACKOFF.get(sessionId);
        if (nextAllowed != null && nextAllowed > System.currentTimeMillis()) {
            return;
        }

        // 触发条件
        if (!chatSummaryTriggerService.shouldSummarize(sessionId)) {
            return;
        }

        boolean success = generateAndUpdateSummary(session);

        if (!success) {
            int newFail = failCount + 1;
            session.setSummaryFailCount(newFail);
            chatSessionMapper.updateById(session);

            BACKOFF.put(sessionId,
                    System.currentTimeMillis() + BACKOFF_MS);

            log.warn("summary failed, sessionId={}, failCount={}",
                    sessionId, newFail);
        } else {
            session.setSummaryFailCount(0);
            chatSessionMapper.updateById(session);
            BACKOFF.remove(sessionId);
        }
    }

    @Transactional
    public boolean generateAndUpdateSummary(ChatSession session) {

        Long sessionId = session.getId();

        List<ChatMessage> doneMessages =
                chatMessageMapper.selectList(
                        new LambdaQueryWrapper<ChatMessage>()
                                .eq(ChatMessage::getSessionId, sessionId)
                                .eq(ChatMessage::getStatus, ChatConst.ST_DONE)
                                .gt(ChatMessage::getSeq, session.getSummarySeq())
                                .orderByAsc(ChatMessage::getSeq)
                );

        if (doneMessages.isEmpty()) {
            return true;
        }

        /* ======================
         * 按轮次分组
         * ====================== */
        Map<Integer, List<ChatMessage>> rounds =
                doneMessages.stream()
                        .collect(Collectors.groupingBy(
                                m -> (m.getSeq() + 1) / 2,
                                LinkedHashMap::new,
                                Collectors.toList()
                        ));

        List<ChatMessage> summaryPairs = new ArrayList<>();
        Integer lastAssistantSeq = null;

        for (List<ChatMessage> round : rounds.values()) {

            ChatMessage lastUser = null;
            ChatMessage lastAssistant = null;

            for (ChatMessage m : round) {

                if (ChatConst.ROLE_USER.equals(m.getRole())
                        && (m.getSeq() & 1) == 1
                        && StringUtils.isNotBlank(m.getContent())) {

                    // 同轮取最后一次 user
                    if (lastUser == null || m.getSeq() >= lastUser.getSeq()) {
                        lastUser = m;
                    }

                } else if (ChatConst.ROLE_ASSISTANT.equals(m.getRole())
                        && (m.getSeq() & 1) == 0
                        && StringUtils.isNotBlank(m.getContent())) {

                    // 同轮取最后一次 assistant
                    if (lastAssistant == null || m.getSeq() >= lastAssistant.getSeq()) {
                        lastAssistant = m;
                    }
                }
            }

            // 只接受“完整轮次”
            if (lastUser == null || lastAssistant == null) {
                continue;
            }

            summaryPairs.add(lastUser);
            summaryPairs.add(lastAssistant);
            lastAssistantSeq = lastAssistant.getSeq();
        }

        if (summaryPairs.isEmpty()) {
            return true;
        }

        try {
            ChatCompletionRequest.Builder b = ChatCompletionRequest.builder()
                    .model(StringUtils.trimToNull(session.getModel()))
                    .maxCompletionTokens(512);

            b.addSystemMessage(
                    "你是一个对话长期记忆压缩器。请将新增对话合并进已有摘要，" +
                            "输出新的长期记忆摘要，保留关键事实，不要复述过程。"
            );

            if (StringUtils.isNotBlank(session.getSummary())) {
                b.addAssistantMessage("【已有摘要】\n" + session.getSummary());
            } else {
                b.addAssistantMessage("【已有摘要】\n(无)");
            }

            for (ChatMessage m : summaryPairs) {
                if (ChatConst.ROLE_USER.equals(m.getRole())) {
                    b.addUserMessage(m.getContent());
                } else {
                    b.addAssistantMessage(m.getContent());
                }
            }

            ChatCompletionResponse resp =
                    deepSeekClient.chatCompletion(b.build()).execute();

            if (resp == null || resp.choices().isEmpty()) {
                return false;
            }

            String newSummary = resp.choices().get(0).message().content();
            if (StringUtils.isBlank(newSummary)) {
                return false;
            }

            session.setSummary(newSummary.trim());
            session.setSummarySeq(lastAssistantSeq);
            chatSessionMapper.updateById(session);

            log.info("summary updated, sessionId={}, summarySeq={}",
                    sessionId, lastAssistantSeq);

            return true;

        } catch (Exception e) {
            log.error("summary generate exception, sessionId={}", sessionId, e);
            return false;
        }
    }
}