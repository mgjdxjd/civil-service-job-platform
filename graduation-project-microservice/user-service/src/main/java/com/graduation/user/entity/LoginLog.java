// 登录日志实体类：记录用户登录行为和登录结果
package com.graduation.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 登录日志实体
 */
@Data
@TableName("login_log")
public class LoginLog {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    // 用户ID
    private Long userId;
    
    // 用户名
    private String username;
    
    // 登录类型 (password/sms/wechat等)
    private String loginType;
    
    // IP地址
    private String ipAddress;
    
    // 登录地点
    private String loginLocation;
    
    // 浏览器信息
    private String browser;
    
    // 操作系统
    private String os;
    
    // 状态 (0:失败, 1:成功)
    private Integer status;
    
    // 错误信息
    private String errorMsg;
    
    // 创建时间
    private Date createTime;
}
