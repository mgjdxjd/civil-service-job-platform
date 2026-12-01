// AI对话历史实体类：存储用户与AI的交互记录
package com.graduation.ai.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("ai_chat_history")
public class AiChatHistory {
    private Long id;
    private Long userId;
    private String prompt;
    private String answer;
    private String chatType;
    private Date createTime;
}