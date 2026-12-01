// 系统公告实体类：存储系统公告、考试通知和政策解读等信息
package com.graduation.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 系统公告实体
 */
@Data
@TableName("system_notice")
public class SystemNotice {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    // 标题
    private String title;
    
    // 内容
    private String content;
    
    // 公告类型 (system:系统公告, exam:考试通知, policy:政策解读)
    private String type;
    
    // 优先级 (low:低, medium:中, high:高)
    private String priority;
    
    // 是否置顶 (0:否, 1:是)
    private Integer isTop;
    
    // 状态 (draft:草稿, published:已发布, archived:已归档)
    private String status;
    
    // 发布时间
    private Date publishTime;
    
    // 创建人ID
    private Long creatorId;
    
    // 创建时间
    private Date createTime;
    
    // 更新时间
    private Date updateTime;
}
