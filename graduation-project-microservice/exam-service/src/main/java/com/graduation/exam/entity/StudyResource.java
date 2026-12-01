// 学习资源实体类：存储文档、视频、试题等学习资源信息
package com.graduation.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 学习资源实体
 */
@Data
@TableName("study_resource")
public class StudyResource {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    // 资源标题
    private String title;
    
    // 资源描述
    private String description;
    
    // 资源类型 (document:文档, video:视频, question:试题, course:课程)
    private String type;
    
    // 考试类型 (公务员/事业单位/教师等)
    private String examType;
    
    // 科目 (行测/申论/面试等)
    private String subject;
    
    // 文件路径
    private String filePath;
    
    // 文件大小
    private Long fileSize;
    
    // 下载次数
    private Integer downloadCount;
    
    // 浏览量
    private Integer viewCount;
    
    // 状态 (draft:草稿, published:已发布, offline:已下架)
    private String status;
    
    // 上传人ID
    private Long uploaderId;
    
    // 创建时间
    private Date createTime;
    
    // 更新时间
    private Date updateTime;
}
