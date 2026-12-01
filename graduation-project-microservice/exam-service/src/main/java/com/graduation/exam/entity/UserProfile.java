// 用户个人资料DTO类：用于跨服务调用时传递用户详细资料信息
package com.graduation.exam.entity;

import lombok.Data;

import java.util.Date;

/**
 * 用户个人资料DTO（用于跨服务调用）
 */
@Data
public class UserProfile {
    
    private Long id;
    
    // 用户ID
    private Long userId;
    
    // 昵称/显示名称（非登录账号）
    private String nickname;
    
    // 真实姓名
    private String realName;
    
    // 身份证号
    private String idCard;
    
    // 手机号
    private String phone;
    
    // 邮箱
    private String email;
    
    // 性别 (0:未知, 1:男, 2:女)
    private Integer gender;
    
    // 出生日期
    private Date birthday;
    
    // 学历 (本科/硕士/博士等)
    private String education;
    
    // 专业
    private String major;
    
    // 毕业院校
    private String school;
    
    // 毕业时间
    private Date graduateTime;
    
    // 是否应届生 (0:否, 1:是)
    private Integer isFresh;
    
    // 意向考试类型 (公务员/事业单位/教师等)
    private String examType;
    
    // 意向地区
    private String targetArea;
    
    // 头像地址
    private String avatar;
    
    // 个人简介
    private String introduction;
    
    // 创建时间
    private Date createTime;
    
    // 更新时间
    private Date updateTime;
}
