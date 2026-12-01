// AI配置数据访问层：提供AI配置信息的数据库操作接口
package com.graduation.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.graduation.ai.entity.AiConfig;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AiConfigMapper extends BaseMapper<AiConfig> {
}
