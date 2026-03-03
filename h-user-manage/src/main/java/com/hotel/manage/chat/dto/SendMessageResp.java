package com.hotel.manage.chat.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "发送消息返回结果")
public class SendMessageResp implements Serializable {

    @ApiModelProperty("会话ID")
    private Long sessionId;

    @ApiModelProperty("用户消息ID")
    private Long userMessageId;

    @ApiModelProperty("助手消息ID（用于轮询）")
    private Long assistantMessageId;

    @ApiModelProperty("助手消息初始状态（PENDING）")
    private String status;
}
