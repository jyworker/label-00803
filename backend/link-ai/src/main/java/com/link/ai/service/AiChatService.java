package com.link.ai.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.link.ai.dto.ChatRequestDTO;
import com.link.ai.entity.AiConversation;
import com.link.ai.entity.AiMessage;
import com.link.ai.mapper.AiConversationMapper;
import com.link.ai.mapper.AiMessageMapper;
import com.link.common.annotation.AuditLog;
import com.link.common.exception.ServiceException;
import com.link.common.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * AI 聊天服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatService {

    private final OpenAiChatModel chatModel;
    private final AiConversationMapper conversationMapper;
    private final AiMessageMapper messageMapper;

    /**
     * 普通对话
     */
    @AuditLog(module = "AI对话", operation = "普通对话")
    public String chat(ChatRequestDTO dto) {
        Long userId = SecurityUtils.getUserId();
        AiConversation conversation = getOrCreateConversation(dto, userId);

        // 保存用户消息
        saveMessage(conversation.getId(), "user", dto.getMessage());

        // 获取历史消息
        List<Message> messages = buildMessages(conversation.getId());

        // 调用 AI
        Prompt prompt = new Prompt(messages);
        String response = chatModel.call(prompt).getResult().getOutput().getText();

        // 保存 AI 回复
        saveMessage(conversation.getId(), "assistant", response);

        log.info("AI 对话完成: conversationId={}", conversation.getId());
        return response;
    }

    /**
     * 流式对话
     */
    @AuditLog(module = "AI对话", operation = "流式对话")
    public Flux<String> chatStream(ChatRequestDTO dto) {
        Long userId = SecurityUtils.getUserId();
        AiConversation conversation = getOrCreateConversation(dto, userId);

        // 保存用户消息
        saveMessage(conversation.getId(), "user", dto.getMessage());

        // 获取历史消息
        List<Message> messages = buildMessages(conversation.getId());

        // 调用 AI（流式）
        Prompt prompt = new Prompt(messages);
        StringBuilder fullResponse = new StringBuilder();

        return chatModel.stream(prompt)
                .map(chatResponse -> {
                    String content = chatResponse.getResult().getOutput().getText();
                    if (content != null) {
                        fullResponse.append(content);
                        return content;
                    }
                    return "";
                })
                .filter(s -> !s.isEmpty())
                .doOnComplete(() -> {
                    // 保存完整回复
                    saveMessage(conversation.getId(), "assistant", fullResponse.toString());
                    log.info("AI 流式对话完成: conversationId={}", conversation.getId());
                });
    }

    /**
     * 获取对话列表
     */
    public List<AiConversation> getConversations() {
        Long userId = SecurityUtils.getUserId();
        return conversationMapper.selectList(new LambdaQueryWrapper<AiConversation>()
                .eq(AiConversation::getUserId, userId)
                .orderByDesc(AiConversation::getUpdateTime));
    }

    /**
     * 获取对话详情（含消息）
     */
    public List<AiMessage> getConversationMessages(Long conversationId) {
        Long userId = SecurityUtils.getUserId();
        AiConversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null || !conversation.getUserId().equals(userId)) {
            throw new ServiceException("对话不存在");
        }

        return messageMapper.selectList(new LambdaQueryWrapper<AiMessage>()
                .eq(AiMessage::getConversationId, conversationId)
                .orderByAsc(AiMessage::getCreateTime));
    }

    /**
     * 删除对话
     */
    @AuditLog(module = "AI对话", operation = "删除对话")
    public void deleteConversation(Long conversationId) {
        Long userId = SecurityUtils.getUserId();
        AiConversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null || !conversation.getUserId().equals(userId)) {
            throw new ServiceException("对话不存在");
        }

        conversationMapper.deleteById(conversationId);
        messageMapper.delete(new LambdaQueryWrapper<AiMessage>()
                .eq(AiMessage::getConversationId, conversationId));

        log.info("删除对话: conversationId={}", conversationId);
    }

    private AiConversation getOrCreateConversation(ChatRequestDTO dto, Long userId) {
        if (dto.getConversationId() != null) {
            AiConversation conversation = conversationMapper.selectById(dto.getConversationId());
            if (conversation != null && conversation.getUserId().equals(userId)) {
                conversation.setUpdateTime(LocalDateTime.now());
                conversationMapper.updateById(conversation);
                return conversation;
            }
        }

        // 创建新对话
        AiConversation conversation = new AiConversation();
        conversation.setUserId(userId);
        conversation.setTitle(StrUtil.sub(dto.getMessage(), 0, 50));
        conversation.setModel(dto.getModel());
        conversation.setCreateTime(LocalDateTime.now());
        conversation.setUpdateTime(LocalDateTime.now());
        conversationMapper.insert(conversation);

        return conversation;
    }

    private void saveMessage(Long conversationId, String role, String content) {
        AiMessage message = new AiMessage();
        message.setConversationId(conversationId);
        message.setRole(role);
        message.setContent(content);
        message.setCreateTime(LocalDateTime.now());
        messageMapper.insert(message);
    }

    private List<Message> buildMessages(Long conversationId) {
        List<AiMessage> history = messageMapper.selectList(new LambdaQueryWrapper<AiMessage>()
                .eq(AiMessage::getConversationId, conversationId)
                .orderByAsc(AiMessage::getCreateTime)
                .last("LIMIT 20")); // 限制上下文长度

        List<Message> messages = new ArrayList<>();
        for (AiMessage msg : history) {
            if ("user".equals(msg.getRole())) {
                messages.add(new UserMessage(msg.getContent()));
            } else if ("assistant".equals(msg.getRole())) {
                messages.add(new AssistantMessage(msg.getContent()));
            }
        }
        return messages;
    }
}
