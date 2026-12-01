// 用户收藏实体类：存储用户对岗位和学习资源的收藏记录
package com.graduation.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户收藏实体（岗位/学习资源）
 */
@Data
@TableName("user_favorite")
public class UserFavorite {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    // 用户ID
    private Long userId;
    
    // 岗位ID（如果是岗位收藏）
    private Long postId;
    
    // 岗位标题
    private String postTitle;
    
    // 考试类型
    private String examType;
    
    // 地区
    private String area;
    
    // 资源ID（如果是学习资源收藏）
    private Long resourceId;
    
    // 资源标题
    private String resourceTitle;
    
    // 资源类型 (document:文档, video:视频, question:试题, course:课程)
    private String resourceType;
    
    // 收藏类型 (post:岗位, resource:学习资源)
    private String favoriteType;
    
    // 创建时间
    private Date createTime;
}
