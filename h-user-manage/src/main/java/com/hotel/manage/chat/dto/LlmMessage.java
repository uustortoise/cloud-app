package com.hotel.manage.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LlmMessage {

    /**
     * system / user / assistant
     */
    private String role;

    private String content;
}
