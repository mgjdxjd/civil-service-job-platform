package com.graduation.exam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.graduation.exam.entity.ExamPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ExamPostMapper extends BaseMapper<ExamPost> {

    /**
     * 岗位汇总（总数 / 总浏览量 / 总收藏数）：1 条聚合 SQL 取代「count + 全表 list + 内存求和」
     */
    @Select("SELECT COUNT(*) AS totalPosts, " +
            "COALESCE(SUM(view_count), 0) AS totalViews, " +
            "COALESCE(SUM(favorite_count), 0) AS totalFavorites " +
            "FROM exam_post")
    Map<String, Object> selectSummary();

    /**
     * 按考试类型、地区分组计数：1 条 UNION ALL 聚合 SQL 取代 2 次全表查询 + 内存 groupingBy
     */
    @Select("SELECT 'type' AS dimType, exam_type AS dimValue, COUNT(*) AS cnt FROM exam_post GROUP BY exam_type " +
            "UNION ALL " +
            "SELECT 'area' AS dimType, area AS dimValue, COUNT(*) AS cnt FROM exam_post GROUP BY area")
    List<Map<String, Object>> selectDimensionCounts();
}