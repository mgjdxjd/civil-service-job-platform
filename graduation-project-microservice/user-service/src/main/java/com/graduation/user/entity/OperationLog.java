// 操作日志实体类：记录用户在系统中的各类操作行为
package com.graduation.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 操作日志实体
 */
@Data
@TableName("operation_log")
public class OperationLog {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    // 用户ID
    private Long userId;
    
    // 用户名
    private String username;
    
    // 操作模块
    private String module;
    
    // 操作类型 (query/add/update/delete/import/export/login/logout)
    private String operationType;
    
    // 操作描述
    private String description;
    
    // 请求URL
    private String requestUrl;
    
    // 请求方法
    private String requestMethod;
    
    // 请求参数
    private String requestParams;
    
    // 响应结果
    private String responseResult;
    
    // IP地址
    private String ipAddress;
    
    // 操作耗时（毫秒）
    private Long costTime;
    
    // 状态 (0:失败, 1:成功)
    private Integer status;
    
    // 错误信息
    private String errorMsg;
    
    // 创建时间
    private Date createTime;
}
