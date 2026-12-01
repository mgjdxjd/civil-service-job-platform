// 用户反馈实体类：存储用户提交的反馈信息和管理员回复
package com.graduation.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户反馈实体
 */
@Data
@TableName("user_feedback")
public class UserFeedback {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    // 用户ID
    private Long userId;
    
    // 反馈类型 (bug:问题反馈, suggestion:功能建议, complaint:投诉, other:其他)
    private String feedbackType;
    
    // 反馈标题
    private String title;
    
    // 反馈内容
    private String content;
    
    // 联系方式（可选）
    private String contact;
    
    // 状态 (pending:待处理, processing:处理中, resolved:已解决, closed:已关闭)
    private String status;
    
    // 管理员回复
    private String adminReply;
    
    // 创建时间
    private Date createTime;
    
    // 更新时间
    private Date updateTime;
}
