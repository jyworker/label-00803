package com.link.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 聊天请求 DTO
 */
@Data
public class ChatRequestDTO {

    /**
     * 对话ID（可选，不传则创建新对话）
     */
    private Long conversationId;

    /**
     * 用户消息
     */
    @NotBlank(message = "消息内容不能为空")
    private String message;

    /**
     * 模型（可选）
     */
    private String model = "gpt-3.5-turbo";
}
