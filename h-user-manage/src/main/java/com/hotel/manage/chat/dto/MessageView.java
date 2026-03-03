package com.hotel.manage.chat.dto;

import com.hotel.model.chat.ChatMessage;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 聊天消息视图对象
 * 用于接口返回给客户端（Android）
 */
@Data
@ApiModel(description = "聊天消息视图")
public class MessageView implements Serializable {

    @ApiModelProperty("消息ID")
    private Long id;

    @ApiModelProperty("所属会话ID")
    private Long sessionId;

    @ApiModelProperty("消息顺序号（会话内递增）")
    private Integer seq;

    @ApiModelProperty("消息角色：user / assistant / system")
    private String role;

    @ApiModelProperty("消息内容")
    private String content;

    @ApiModelProperty("消息状态：PENDING / RUNNING / DONE / FAILED / CANCELED")
    private String status;

    @ApiModelProperty("创建时间（毫秒时间戳）")
    private Long createdAt;

    public static MessageView from(ChatMessage m) {
        MessageView v = new MessageView();
        v.setId(m.getId());
        v.setSessionId(m.getSessionId());
        v.setSeq(m.getSeq());
        v.setRole(m.getRole());
        v.setContent(m.getContent());
        v.setStatus(m.getStatus());
        v.setCreatedAt(
                m.getCreatedAt() == null ? null : m.getCreatedAt().getTime()
        );
        return v;
    }
}
