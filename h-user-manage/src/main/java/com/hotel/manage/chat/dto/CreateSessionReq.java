package com.hotel.manage.chat.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 创建聊天会话请求
 */
@Data
@ApiModel(description = "创建聊天会话请求")
public class CreateSessionReq implements Serializable {

    @ApiModelProperty(
            value = "会话标题",
            example = "关于睡眠质量的咨询",
            required = false
    )
    private String title;

    @ApiModelProperty(
            value = "系统提示词（system role）",
            example = "你是一个专业的健康管理助手",
            required = false
    )
    private String systemPrompt;

    @ApiModelProperty(
            value = "模型名称（可选，默认使用系统配置模型）",
            example = "deepseek-chat",
            required = false
    )
    private String model;
}
