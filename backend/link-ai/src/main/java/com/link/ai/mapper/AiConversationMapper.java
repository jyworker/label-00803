package com.link.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.link.ai.entity.AiConversation;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI 对话 Mapper
 */
@Mapper
public interface AiConversationMapper extends BaseMapper<AiConversation> {
}
