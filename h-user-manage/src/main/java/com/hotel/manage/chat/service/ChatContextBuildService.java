package com.hotel.manage.chat.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotel.common.constants.ChatConst;
import com.hotel.manage.chat.dto.LlmMessage;
import com.hotel.manage.chat.mapper.ChatMessageMapper;
import com.hotel.manage.chat.mapper.ChatSessionMapper;
import com.hotel.model.chat.ChatMessage;
import com.hotel.model.chat.ChatSession;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatContextBuildService {

    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;

    /**
     * 构建【普通对话】上下文
     * <p>
     * 设计约定：
     * - seq：user=奇数，assistant=偶数
     * - 一轮对话 = (2k-1 user) + (2k assistant)
     * - seq 允许轮空
     * - 只使用 status = DONE 的消息
     */
    public List<LlmMessage> buildChatContext(Long sessionId, int maxTurns) {

        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session == null) {
            return Collections.emptyList();
        }

        List<LlmMessage> context = new ArrayList<>();

        /* ========== system prompt ========== */
        StringBuilder systemPrompt = new StringBuilder();

        if (StringUtils.isNotBlank(session.getSystemPrompt())) {
            systemPrompt.append(session.getSystemPrompt().trim());
        }

        if (StringUtils.isNotBlank(session.getHealthContext())) {
            if (systemPrompt.length() > 0) systemPrompt.append("\n\n");
            systemPrompt.append(session.getHealthContext().trim());
        }

        if (StringUtils.isNotBlank(session.getSummary())) {
            if (systemPrompt.length() > 0) systemPrompt.append("\n\n");
            systemPrompt.append("【以下是此前对话的摘要，仅用于上下文参考】\n")
                    .append(session.getSummary().trim());
        }

        if (systemPrompt.length() > 0) {
            context.add(new LlmMessage(ChatConst.ROLE_SYSTEM, systemPrompt.toString()));
        }

        /* ========== 拉取 DONE 消息 ========== */
        int limit = Math.max(10, maxTurns * 2);

        List<ChatMessage> messages =
                chatMessageMapper.selectList(
                        new LambdaQueryWrapper<ChatMessage>()
                                .eq(ChatMessage::getSessionId, sessionId)
                                .gt(ChatMessage::getSeq, session.getSummarySeq())
                                .eq(ChatMessage::getStatus, ChatConst.ST_DONE)
                                .in(ChatMessage::getRole,
                                        ChatConst.ROLE_USER,
                                        ChatConst.ROLE_ASSISTANT)
                                .orderByAsc(ChatMessage::getSeq)
                                .last("limit " + limit)
                );

        if (messages.isEmpty()) {
            return context;
        }

        /* ========== 按轮次分组（seq 允许重复） ========== */
        Map<Integer, List<ChatMessage>> rounds = new LinkedHashMap<>();

        for (ChatMessage m : messages) {
            int round = (m.getSeq() + 1) / 2;
            rounds.computeIfAbsent(round, k -> new ArrayList<>()).add(m);
        }

        int addedRounds = 0;

        for (List<ChatMessage> roundMsgs : rounds.values()) {
            if (addedRounds >= maxTurns) break;

            ChatMessage lastUser = null;
            ChatMessage lastAssistant = null;

            for (ChatMessage m : roundMsgs) {
                if (ChatConst.ROLE_USER.equals(m.getRole())
                        && (m.getSeq() & 1) == 1
                        && StringUtils.isNotBlank(m.getContent())) {
                    lastUser = m;
                } else if (ChatConst.ROLE_ASSISTANT.equals(m.getRole())
                        && (m.getSeq() & 1) == 0
                        && StringUtils.isNotBlank(m.getContent())) {
                    lastAssistant = m;
                }
            }

            // 没有 user，这一轮直接丢
            if (lastUser == null) continue;

            context.add(new LlmMessage(ChatConst.ROLE_USER, lastUser.getContent()));

            if (lastAssistant != null) {
                context.add(new LlmMessage(ChatConst.ROLE_ASSISTANT, lastAssistant.getContent()));
            }

            addedRounds++;
        }

        /* ==========最后必须是 user ========== */
        if (!context.isEmpty()
                && ChatConst.ROLE_ASSISTANT.equals(context.get(context.size() - 1).getRole())) {
            context.remove(context.size() - 1);
        }

        context.add(new LlmMessage(
                ChatConst.ROLE_SYSTEM,
                "请始终使用用户最近一次输入所使用的语言进行回复。" +
                        "如果用户混合使用多种语言，请以主要语种回复。"
        ));

        return context;
    }
}