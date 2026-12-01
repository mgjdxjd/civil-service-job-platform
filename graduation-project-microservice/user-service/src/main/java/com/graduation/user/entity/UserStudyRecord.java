// 用户学习记录实体类：跟踪用户对学习资源的学习进度和时长
package com.graduation.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户学习记录实体
 */
@Data
@TableName("user_study_record")
public class UserStudyRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    // 用户ID
    private Long userId;
    
    // 资源ID
    private Long resourceId;
    
    // 资源标题
    private String resourceTitle;
    
    // 资源类型 (document:文档, video:视频, question:试题, course:课程)
    private String resourceType;
    
    // 学习时长（分钟）
    private Integer studyDuration;
    
    // 学习进度（百分比）
    private Integer studyProgress;
    
    // 学习状态 (learning:学习中, completed:已完成)
    private String studyStatus;
    
    // 创建时间
    private Date createTime;
    
    // 更新时间
    private Date updateTime;
}
