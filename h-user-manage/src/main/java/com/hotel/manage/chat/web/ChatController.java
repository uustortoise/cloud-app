package com.hotel.manage.chat.web;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hotel.common.constants.ChatConst;
import com.hotel.manage.chat.dto.CreateSessionReq;
import com.hotel.manage.chat.dto.MessageView;
import com.hotel.manage.chat.dto.SendMessageReq;
import com.hotel.manage.chat.dto.SendMessageResp;
import com.hotel.manage.chat.mapper.ChatMessageMapper;
import com.hotel.manage.chat.mapper.ChatSessionMapper;
import com.hotel.manage.chat.mq.ChatMqProducer;
import com.hotel.manage.chat.service.ChatAccessService;
import com.hotel.manage.chat.service.ChatMessageService;
import com.hotel.manage.chat.service.ChatSessionService;
import com.hotel.model.chat.ChatMessage;
import com.hotel.model.chat.ChatSession;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.result.ResponseResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.util.TextUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Min;
import java.util.*;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
@Slf4j
public class ChatController {

    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final ChatMessageService chatMessageService;

    private final ChatAccessService chatAccessService;
    private final ChatSessionService chatSessionService;
    private final ChatMqProducer chatMqProducer;

    @PostMapping("/sessions")
    public ResponseResult<ChatSession> createSession(
            @RequestAttribute("userId") Integer userId,
            @RequestAttribute("channel") String channel,
            @RequestAttribute("deviceGroupId") Integer groupId,
            @RequestBody CreateSessionReq req
    ) {
        if (userId == null || groupId == null || TextUtils.isEmpty(channel)) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        ChatSession session = chatSessionService.createDailySession(userId, groupId, channel, req.getSystemPrompt());
        chatSessionMapper.insert(session);
        return new ResponseResult<>(CommonCode.SUCCESS, session);
    }

    @PostMapping("/messages")
    public ResponseResult<SendMessageResp> sendMessage(
            @RequestAttribute("userId") Integer userId,
            @RequestAttribute("channel") String channel,
            @RequestAttribute("deviceGroupId") Integer groupId,
            @RequestBody SendMessageReq req
    ) {
        if (req.getRetryAssistantId() != null) {

            ChatMessage assistant =
                    chatMessageMapper.selectById(req.getRetryAssistantId());

            if (assistant == null
                    || !ChatConst.ROLE_ASSISTANT.equals(assistant.getRole())) {
                return new ResponseResult<>(CommonCode.INVALID_PARAM);
            }

            ChatSession session =
                    chatAccessService.mustSession(
                            assistant.getSessionId(), userId, channel);

            if (session == null) {
                return new ResponseResult<>(CommonCode.DATE_NOT_EXIST);
            }

            // 已被 summary 吃掉的轮次，禁止 retry
            if (assistant.getSeq() <= session.getSummarySeq()) {
                return new ResponseResult<>(CommonCode.INVALID_PARAM);
            }

            int updated = chatMessageMapper.update(
                    null,
                    new LambdaUpdateWrapper<ChatMessage>()
                            .eq(ChatMessage::getId, assistant.getId())
                            .eq(ChatMessage::getStatus, ChatConst.ST_FAILED)
                            .set(ChatMessage::getStatus, ChatConst.ST_PENDING)
                            .set(ChatMessage::getContent, null)
                            .set(ChatMessage::getErrorMsg, null)
            );

            if (updated == 0) {
                List<ChatMessage> users = chatMessageMapper.selectList(
                        new LambdaQueryWrapper<ChatMessage>()
                                .eq(ChatMessage::getSessionId, assistant.getSessionId())
                                .eq(ChatMessage::getRole, ChatConst.ROLE_USER)
                                .eq(ChatMessage::getSeq, assistant.getSeq() - 1)
                                .orderByDesc(ChatMessage::getId)
                                .last("limit 1")
                );
                ChatMessage user = users.isEmpty() ? null : users.get(0);
                return new ResponseResult<>(
                        CommonCode.SUCCESS,
                        new SendMessageResp(
                                session.getId(),
                                user != null ? user.getId() : null,
                                assistant.getId(),
                                assistant.getStatus()
                        )
                );
            }

            chatMqProducer.sendGenerate(session.getId(), assistant.getId());

            return new ResponseResult<>(
                    CommonCode.SUCCESS,
                    new SendMessageResp(
                            session.getId(),
                            null,
                            assistant.getId(),
                            ChatConst.ST_PENDING
                    )
            );
        }

        String content = StringUtils.trimToEmpty(req.getContent());
        if (content.isEmpty()) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }

        ChatSession session;
        boolean renew = Boolean.TRUE.equals(req.getRenew());
        if (renew) {
            session = chatSessionService.createDailySession(userId, groupId, channel, req.getSystemPrompt());
        } else if (req.getSessionId() != null) {
            session = chatAccessService.mustSession(req.getSessionId(), userId, channel);
            if (session == null) {
                session = chatSessionService.createDailySession(userId, groupId, channel, req.getSystemPrompt());
            }
        } else {
            session = chatSessionService.createDailySession(userId, groupId, channel, req.getSystemPrompt());
        }

        Long sessionId = session.getId();
        int seq = chatSessionService.nextSeq(sessionId);

        // user
        ChatMessage userMsg = new ChatMessage();
        userMsg.setSessionId(sessionId);
        userMsg.setSeq(seq);
        userMsg.setRole(ChatConst.ROLE_USER);
        userMsg.setContent(content);
        userMsg.setStatus(ChatConst.ST_DONE);
        chatMessageMapper.insert(userMsg);

        // assistant
        ChatMessage assistantMsg = new ChatMessage();
        assistantMsg.setSessionId(sessionId);
        assistantMsg.setSeq(seq + 1);
        assistantMsg.setRole(ChatConst.ROLE_ASSISTANT);
        assistantMsg.setStatus(ChatConst.ST_PENDING);
        chatMessageMapper.insert(assistantMsg);

        session.setSeq(seq + 1);
        session.setUpdatedAt(new Date());
        chatSessionMapper.updateById(session);

        chatMqProducer.sendGenerate(sessionId, assistantMsg.getId());

        return new ResponseResult<>(
                CommonCode.SUCCESS,
                new SendMessageResp(
                        sessionId,
                        userMsg.getId(),
                        assistantMsg.getId(),
                        ChatConst.ST_PENDING
                )
        );
    }

    @GetMapping("/messages/{messageId}")
    public ResponseResult<MessageView> getMessage(
            @RequestAttribute("userId") Integer userId,
            @RequestAttribute("channel") String channel,
            @PathVariable Long messageId
    ) {
        ChatMessage msg = chatMessageMapper.selectById(messageId);
        if (msg == null) {
            return new ResponseResult<>(CommonCode.DATE_NOT_EXIST);
        }

        ChatSession session = chatAccessService.mustSession(msg.getSessionId(), userId, channel);
        if (session == null) {
            return new ResponseResult<>(CommonCode.DATE_NOT_EXIST);
        }
        return new ResponseResult<>(CommonCode.SUCCESS, MessageView.from(msg));
    }

    @PostMapping("/messages/{messageId}/cancel")
    public ResponseResult<Map<String, Object>> cancelMessage(
            @RequestAttribute("userId") Integer userId,
            @RequestAttribute("channel") String channel,
            @PathVariable Long messageId
    ) {
        ChatMessage assistant = chatMessageMapper.selectById(messageId);
        if (assistant == null) {
            return new ResponseResult<>(CommonCode.SUCCESS);
        }

        if (!ChatConst.ROLE_ASSISTANT.equals(assistant.getRole())) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }

        ChatSession session =
                chatAccessService.mustSession(assistant.getSessionId(), userId, channel);
        if (session == null) {
            return new ResponseResult<>(CommonCode.DATE_NOT_EXIST);
        }

        ChatMessage user = chatMessageMapper.selectOne(
                new LambdaQueryWrapper<ChatMessage>()
                        .eq(ChatMessage::getSessionId, assistant.getSessionId())
                        .eq(ChatMessage::getSeq, assistant.getSeq() - 1)
                        .eq(ChatMessage::getRole, ChatConst.ROLE_USER)
        );

        if (user != null) {
            user.setStatus(ChatConst.ST_CANCELED);
            chatMessageMapper.updateById(user);
        }

        assistant.setStatus(ChatConst.ST_CANCELED);
        assistant.setErrorMsg("用户取消");
        chatMessageMapper.updateById(assistant);

        HashMap<String, Object> result = new HashMap<>();
        result.put("status", "CANCELED");
        return new ResponseResult<>(CommonCode.SUCCESS, result);
    }

    @GetMapping("/sessions/{sessionId}/messages")
    public ResponseResult<List<MessageView>> listMessages(
            @RequestAttribute("userId") Integer userId,
            @RequestAttribute("channel") String channel,
            @PathVariable Long sessionId,
            @RequestParam(required = false) Integer beforeSeq,
            @RequestParam(required = false) Long beforeId,
            @RequestParam(defaultValue = "50") int limit
    ) {
        ChatSession session = chatAccessService.mustSession(sessionId, userId, channel);
        if (session == null) {
            return new ResponseResult<>(CommonCode.DATE_NOT_EXIST);
        }

        LambdaQueryWrapper<ChatMessage> qw =
                new LambdaQueryWrapper<ChatMessage>()
                        .eq(ChatMessage::getSessionId, sessionId);

        if (beforeSeq != null && beforeId != null) {
            qw.and(w -> w
                    .lt(ChatMessage::getSeq, beforeSeq)
                    .or(o -> o
                            .eq(ChatMessage::getSeq, beforeSeq)
                            .lt(ChatMessage::getId, beforeId)
                    )
            );
        }

        qw.orderByDesc(ChatMessage::getSeq)
                .orderByDesc(ChatMessage::getId)
                .last("limit " + Math.min(limit, 200));

        List<ChatMessage> list = chatMessageMapper.selectList(qw);

        Collections.reverse(list);

        List<MessageView> result = new ArrayList<>(list.size());
        for (ChatMessage m : list) {
            result.add(MessageView.from(m));
        }

        return new ResponseResult<>(CommonCode.SUCCESS, result);
    }

    @GetMapping("/sessions")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('nxtdata:list')")
    public ResponseResult<Object> listSessions(@RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1) Integer pageNum,
                                               @RequestParam(value = "size", required = false, defaultValue = "10") @Min(value = -1) Integer size,
                                               @RequestHeader(required = false) GroupDataSearch data) {
        log.info(">>>>>> 入参[查询ChatSession会话列表] : pageNum = {}, size = {},  GroupDayReportSearch = {}", pageNum, size, JSON.toJSONString(data));
        return chatSessionService.queryList(pageNum, size, data);
    }

    @GetMapping("/messages")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('nxtdata:list')")
    public ResponseResult<Object> listMessages(@RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1) Integer pageNum,
                                               @RequestParam(value = "size", required = false, defaultValue = "10") @Min(value = -1) Integer size,
                                               @RequestHeader(required = false) GroupDataSearch data) {
        log.info(">>>>>> 入参[查询ChatMessage消息列表] : pageNum = {}, size = {},  GroupDayReportSearch = {}", pageNum, size, JSON.toJSONString(data));
        return chatMessageService.queryList(pageNum, size, data);
    }

}
