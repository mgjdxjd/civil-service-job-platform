// 用户资料DTO类：简化版用户信息，用于推荐算法和岗位匹配
package com.graduation.exam.entity;

import lombok.Data;

import java.util.Date;

/**
 * 用户资料DTO（用于跨服务调用）
 */
@Data
public class UserProfileDTO {
    
    private Long id;
    
    // 用户ID
    private Long userId;
    
    // 昵称/显示名称
    private String nickname;
    
    // 真实姓名
    private String realName;
    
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
    
    // 意向考试类型
    private String examType;
    
    // 意向地区
    private String targetArea;
}
