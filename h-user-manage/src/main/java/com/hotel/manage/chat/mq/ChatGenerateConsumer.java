package com.hotel.manage.chat.mq;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.common.constants.ChatConst;
import com.hotel.common.constants.MQConstants;
import com.hotel.manage.chat.dto.LlmMessage;
import com.hotel.manage.chat.mapper.ChatMessageMapper;
import com.hotel.manage.chat.mapper.ChatSessionMapper;
import com.hotel.manage.chat.mq.msg.ChatGenerateMqMsg;
import com.hotel.manage.chat.service.ChatContextBuildService;
import com.hotel.manage.chat.mq.ChatSummaryMqProducer;
import com.hotel.model.chat.ChatMessage;
import com.hotel.model.chat.ChatSession;
import io.github.pigmesh.ai.deepseek.core.DeepSeekClient;
import io.github.pigmesh.ai.deepseek.core.chat.ChatCompletionRequest;
import io.github.pigmesh.ai.deepseek.core.chat.ChatCompletionResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatGenerateConsumer {

    private final ObjectMapper objectMapper;

    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;

    private final ChatContextBuildService chatContextBuildService;
    private final ChatSummaryMqProducer chatSummaryMqProducer;

    private final DeepSeekClient deepSeekClient;

    /**
     * Chat 生成消息 Consumer
     */
    @RabbitListener(
            queues = MQConstants.Queue.Q_CHAT_GENERATE,
            concurrency = "2",
            ackMode = "AUTO",
            containerFactory = "chatGenerateFactory"
    )
    @Transactional
    public void handle(org.springframework.amqp.core.Message message) {

        ChatGenerateMqMsg mqMsg;
        try {
            mqMsg = objectMapper.readValue(message.getBody(), ChatGenerateMqMsg.class);
        } catch (Exception e) {
            log.error("Chat MQ message deserialize failed", e);
            return;
        }

        Long assistantMsgId = mqMsg.getAssistantMsgId();
        if (assistantMsgId == null) {
            return;
        }

        ChatMessage current = chatMessageMapper.selectById(assistantMsgId);
        if (current == null) {
            return;
        }

        // 只有 PENDING 才允许进入生成
        if (!ChatConst.ST_PENDING.equals(current.getStatus())) {
            return;
        }

        /* ---------- CAS 抢占：PENDING → RUNNING ---------- */
        int updated = chatMessageMapper.update(
                null,
                new LambdaUpdateWrapper<ChatMessage>()
                        .eq(ChatMessage::getId, assistantMsgId)
                        .eq(ChatMessage::getStatus, ChatConst.ST_PENDING)
                        .set(ChatMessage::getStatus, ChatConst.ST_RUNNING)
        );

        if (updated != 1) {
            return;
        }

        ChatMessage assistant = chatMessageMapper.selectById(assistantMsgId);
        if (assistant == null) {
            return;
        }

        /* ---------- 校验 session ---------- */
        ChatSession session = chatSessionMapper.selectById(assistant.getSessionId());
        if (session == null) {
            chatMessageMapper.update(
                    null,
                    new LambdaUpdateWrapper<ChatMessage>()
                            .eq(ChatMessage::getId, assistantMsgId)
                            .eq(ChatMessage::getStatus, ChatConst.ST_RUNNING)
                            .set(ChatMessage::getStatus, ChatConst.ST_FAILED)
                            .set(ChatMessage::getErrorMsg, "session not found")
            );
            return;
        }

        try {
            List<LlmMessage> context =
                    chatContextBuildService.buildChatContext(session.getId(), 10);

            ChatCompletionRequest.Builder builder =
                    ChatCompletionRequest.builder()
                            .model(StringUtils.trimToNull(session.getModel()))
                            .maxCompletionTokens(2048);

            for (LlmMessage m : context) {
                switch (m.getRole()) {
                    case ChatConst.ROLE_SYSTEM:
                        builder.addSystemMessage(m.getContent());
                        break;
                    case ChatConst.ROLE_USER:
                        builder.addUserMessage(m.getContent());
                        break;
                    default:
                        builder.addAssistantMessage(m.getContent());
                        break;
                }
            }

            ChatCompletionResponse response =
                    deepSeekClient.chatCompletion(builder.build()).execute();

            /* ---------- 再次 cancel 检查 ---------- */
            ChatMessage latest = chatMessageMapper.selectById(assistantMsgId);
            if (latest == null || ChatConst.ST_CANCELED.equals(latest.getStatus())) {
                log.info("assistant canceled during generation, id={}", assistantMsgId);
                return;
            }

            String content = response.choices()
                    .get(0)
                    .message()
                    .content();

            chatMessageMapper.update(
                    null,
                    new LambdaUpdateWrapper<ChatMessage>()
                            .eq(ChatMessage::getId, assistantMsgId)
                            .eq(ChatMessage::getStatus, ChatConst.ST_RUNNING)
                            .set(ChatMessage::getContent, content)
                            .set(ChatMessage::getStatus, ChatConst.ST_DONE)
                            .set(ChatMessage::getErrorMsg, null)
            );

            /* ---------- 异步触发 summary ---------- */
            chatSummaryMqProducer.send(session.getId());

        } catch (Exception e) {

            log.error("Chat generate failed, assistantMsgId={}", assistantMsgId, e);
            // 只允许 RUNNING → FAILED，防止覆盖 CANCELED
            chatMessageMapper.update(
                    null,
                    new LambdaUpdateWrapper<ChatMessage>()
                            .eq(ChatMessage::getId, assistantMsgId)
                            .eq(ChatMessage::getStatus, ChatConst.ST_RUNNING)
                            .set(ChatMessage::getStatus, ChatConst.ST_FAILED)
                            .set(ChatMessage::getErrorMsg, e.getMessage())
            );
        }
    }
}