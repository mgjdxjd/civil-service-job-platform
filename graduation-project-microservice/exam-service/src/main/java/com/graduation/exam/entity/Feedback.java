// 反馈实体类：存储用户提交的留言反馈和管理员回复
package com.graduation.exam.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("feedback")
public class Feedback {
    private Long id;
    private Long userId;
    private String feedbackType;
    private String title;
    private String content;
    private String contact;
    private String reply;
    private String status;
    private Date createTime;
    private Date replyTime;
}