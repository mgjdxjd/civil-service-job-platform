// AI配置实体类：存储DeepSeek API的配置信息（密钥、模型参数等）
package com.graduation.ai.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("ai_config")
public class AiConfig {
    private Integer id;
    private String apiKey;
    private String modelName;
    private Double temperature;
    private Integer maxTokens;
    private Integer status;
}
