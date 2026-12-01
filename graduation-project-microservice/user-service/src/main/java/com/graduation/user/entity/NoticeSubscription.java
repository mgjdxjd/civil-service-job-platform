// 公告订阅实体类：存储用户对不同类型公告的订阅偏好
package com.graduation.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 公告订阅实体
 */
@Data
@TableName("notice_subscription")
public class NoticeSubscription {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    // 用户ID
    private Long userId;
    
    // 订阅类型 (system:系统公告, exam:考试通知, policy:政策解读, all:全部)
    private String subscriptionType;
    
    // 创建时间
    private Date createTime;
}
