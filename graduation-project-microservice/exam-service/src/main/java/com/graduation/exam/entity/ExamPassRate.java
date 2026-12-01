// 考试通过率实体类：存储各岗位的历年通过率、报名人数和录取数据
package com.graduation.exam.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("exam_pass_rate")
public class ExamPassRate {
    private Long id;
    private Long postId;
    private Integer examYear;
    private Double passRate;
    private Integer registerCount;
    private Integer admitCount;
    private Double lowestScore;
}
