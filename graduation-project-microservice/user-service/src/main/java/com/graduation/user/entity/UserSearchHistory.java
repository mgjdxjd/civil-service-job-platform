// 用户搜索历史实体类：记录用户的搜索关键词和搜索结果
package com.graduation.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户搜索历史实体
 */
@Data
@TableName("user_search_history")
public class UserSearchHistory {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    // 用户ID
    private Long userId;
    
    // 搜索关键词
    private String keyword;
    
    // 搜索结果数量
    private Integer resultCount;
    
    // 创建时间
    private Date createTime;
}
