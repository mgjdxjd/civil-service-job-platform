// 系统配置实体类：存储系统运行时的各类配置参数
package com.graduation.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 系统配置实体
 */
@Data
@TableName("system_config")
public class SystemConfig {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    // 配置键
    private String configKey;
    
    // 配置值
    private String configValue;
    
    // 配置描述
    private String description;
    
    // 配置类型 (string/number/boolean/json)
    private String configType;
    
    // 是否系统配置 (0:否, 1:是)
    private Integer isSystem;
    
    // 创建时间
    private Date createTime;
    
    // 更新时间
    private Date updateTime;
}
