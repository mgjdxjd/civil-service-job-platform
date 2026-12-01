// AI对话历史数据访问层：提供对话记录的数据库操作接口
package com.graduation.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.graduation.ai.entity.AiChatHistory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AiChatHistoryMapper extends BaseMapper<AiChatHistory> {
}
