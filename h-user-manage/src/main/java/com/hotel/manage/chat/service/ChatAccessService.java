package com.hotel.manage.chat.service;

import com.hotel.manage.chat.mapper.ChatSessionMapper;
import com.hotel.model.chat.ChatSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ChatAccessService {

    private final ChatSessionMapper chatSessionMapper;

    public ChatSession mustSession(Long sessionId, Integer userId, String channel) {

        ChatSession s = chatSessionMapper.selectById(sessionId);
        if (s == null) {
            return null;
        }

        if (!Objects.equals(s.getUserId(), userId)) {
            return null;
        }

        int channelId;
        try {
            channelId = Integer.parseInt(channel);
        } catch (NumberFormatException e) {
            return null;
        }

        if (!Objects.equals(s.getChannelId(), channelId)) {
            return null;
        }

        return s;
    }
}
