// 用户个人资料实体类：存储用户详细个人信息、学历背景和考试意向
package com.graduation.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户个人资料实体
 */
@Data
@TableName("user_profile")
public class UserProfile {
    
    @TableId(type = IdType.AUTO)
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
