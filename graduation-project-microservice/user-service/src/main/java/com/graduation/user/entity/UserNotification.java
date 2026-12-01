// 用户通知实体类：存储系统推送给用户的各类通知消息
package com.graduation.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户通知实体
 */
@Data
@TableName("user_notification")
public class UserNotification {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    // 用户ID
    private Long userId;
    
    // 公告ID
    private Long noticeId;
    
    // 公告标题
    private String noticeTitle;
    
    // 公告类型 (system:系统公告, exam:考试通知, policy:政策解读, admin:管理员通知)
    private String noticeType;
    
    // 通知内容
    private String content;
    
    // 是否已读 (0:未读, 1:已读)
    private Integer isRead;
    
    // 创建时间
    private Date createTime;
}