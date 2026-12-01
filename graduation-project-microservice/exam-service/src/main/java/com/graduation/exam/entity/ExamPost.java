// 考试岗位实体类：存储公务员、事业单位等考试的岗位信息和要求
package com.graduation.exam.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("exam_post")
public class ExamPost {
    private Long id;
    private String title;
    private String examType;          // 公务员/事业单位/三支一扶
    private String unitName;          // 招录单位
    private String majorRequire;      // 专业要求
    private String majorCategory;     // 专业大类
    private String educationRequire;  // 学历要求
    private Integer freshRequire;     // 是否限应届：0不限，1仅限应届
    private String area;              // 工作地区
    private Integer postCount;        // 招录人数
    private String salaryRange;       // 薪资范围
    private String description;       // 岗位描述
    private Integer viewCount;        // 浏览量
    private Integer favoriteCount;    // 收藏量
    private String competitionLevel;  // 竞争程度 (low/medium/high)
    private Date createTime;
    private Date updateTime;
}