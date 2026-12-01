// AI对话历史服务类：提供对话记录的增删改查业务逻辑
package com.graduation.ai.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.ai.entity.AiChatHistory;
import com.graduation.ai.mapper.AiChatHistoryMapper;
import org.springframework.stereotype.Service;

@Service
public class AiChatHistoryService extends ServiceImpl<AiChatHistoryMapper, AiChatHistory> {
}
