// AI配置服务类：提供AI配置信息的管理业务逻辑
package com.graduation.ai.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.ai.entity.AiConfig;
import com.graduation.ai.mapper.AiConfigMapper;
import org.springframework.stereotype.Service;

@Service
public class AiConfigService extends ServiceImpl<AiConfigMapper, AiConfig> {
}
