package com.link.ai.controller;

import com.link.ai.dto.ChatRequestDTO;
import com.link.ai.entity.AiConversation;
import com.link.ai.entity.AiMessage;
import com.link.ai.service.AiChatService;
import com.link.common.core.domain.R;
import com.link.common.exception.ServiceException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * AI 接口
 */
@Slf4j
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiChatService chatService;

    /**
     * AI 对话
     */
    @PostMapping("/chat")
    public R<String> chat(@Valid @RequestBody ChatRequestDTO dto) {
        try {
            return R.ok(chatService.chat(dto));
        } catch (Exception e) {
            log.error("AI 对话失败", e);
            throw new ServiceException("AI 服务暂不可用，请检查 API Key 配置");
        }
    }

    /**
     * AI 流式对话
     */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@Valid @RequestBody ChatRequestDTO dto) {
        try {
            return chatService.chatStream(dto);
        } catch (Exception e) {
            log.error("AI 流式对话失败", e);
            return Flux.error(new ServiceException("AI 服务暂不可用，请检查 API Key 配置"));
        }
    }

    /**
     * 获取对话列表
     */
    @GetMapping("/conversations")
    public R<List<AiConversation>> getConversations() {
        return R.ok(chatService.getConversations());
    }

    /**
     * 获取对话详情
     */
    @GetMapping("/conversations/{id}")
    public R<List<AiMessage>> getConversationMessages(@PathVariable Long id) {
        return R.ok(chatService.getConversationMessages(id));
    }

    /**
     * 删除对话
     */
    @DeleteMapping("/conversations/{id}")
    public R<Void> deleteConversation(@PathVariable Long id) {
        chatService.deleteConversation(id);
        return R.ok();
    }
}
