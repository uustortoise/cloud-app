package com.hotel.manage.chat.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotel.common.constants.ChatConst;
import com.hotel.manage.chat.mapper.ChatMessageMapper;
import com.hotel.manage.chat.mapper.ChatSessionMapper;
import com.hotel.model.chat.ChatMessage;
import com.hotel.model.chat.ChatSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatSummaryTriggerService {

    /**
     * 已完成的最小轮次数（assistant DONE 数）
     */
    private static final int MIN_DONE_TURNS_TOTAL = 10;

    /**
     * summary 之后新增的最小轮次数
     */
    private static final int MIN_NEW_TURNS_AFTER_SUMMARY = 5;

    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;

    public boolean shouldSummarize(Long sessionId) {

        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session == null) {
            return false;
        }

        /* ======================
         * 已完成轮次总数
         * ====================== */
        Long doneTurnsTotal = chatMessageMapper.selectCount(
                new LambdaQueryWrapper<ChatMessage>()
                        .eq(ChatMessage::getSessionId, sessionId)
                        .eq(ChatMessage::getStatus, ChatConst.ST_DONE)
                        .eq(ChatMessage::getRole, ChatConst.ROLE_ASSISTANT)
                        .apply("seq % 2 = 0")   // assistant = 偶数 seq
        );

        if (doneTurnsTotal == null || doneTurnsTotal < MIN_DONE_TURNS_TOTAL) {
            return false;
        }

        /* ======================
         * summary 之后新增的完成轮次
         * ====================== */
        Long newDoneTurns = chatMessageMapper.selectCount(
                new LambdaQueryWrapper<ChatMessage>()
                        .eq(ChatMessage::getSessionId, sessionId)
                        .eq(ChatMessage::getStatus, ChatConst.ST_DONE)
                        .eq(ChatMessage::getRole, ChatConst.ROLE_ASSISTANT)
                        .gt(ChatMessage::getSeq, session.getSummarySeq())
                        .apply("seq % 2 = 0")
        );

        return newDoneTurns != null
                && newDoneTurns >= MIN_NEW_TURNS_AFTER_SUMMARY;
    }
}
