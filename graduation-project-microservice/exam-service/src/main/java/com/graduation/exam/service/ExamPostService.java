package com.graduation.exam.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.exam.entity.ExamPost;
import com.graduation.exam.mapper.ExamPostMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ExamPostService extends ServiceImpl<ExamPostMapper, ExamPost> {

    /**
     * 岗位汇总：总数、总浏览量、总收藏数（1 条聚合 SQL）
     */
    public Map<String, Object> summary() {
        return baseMapper.selectSummary();
    }

    /**
     * 按考试类型 / 地区分组的岗位数（1 条 UNION ALL 聚合 SQL）
     */
    public List<Map<String, Object>> countDimensions() {
        return baseMapper.selectDimensionCounts();
    }
}
