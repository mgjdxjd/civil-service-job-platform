package com.graduation.exam.util;

import com.graduation.exam.entity.ExamPost;
import com.graduation.exam.entity.UserProfile;
import lombok.extern.slf4j.Slf4j;

/**
 * 多因素加权匹配算法
 * 用于计算用户与岗位的匹配度
 */
@Slf4j
public class MatchScoreCalculator {

    // 权重配置（可调整）
    private static final double WEIGHT_MAJOR = 0.30;        // 专业匹配 30%
    private static final double WEIGHT_EDUCATION = 0.20;    // 学历匹配 20%
    private static final double WEIGHT_FRESH = 0.15;        // 应届匹配 15%
    private static final double WEIGHT_AREA = 0.15;         // 地区匹配 15%
    private static final double WEIGHT_COMPETITION = 0.10;  // 竞争度 10%
    private static final double WEIGHT_SALARY = 0.05;       // 薪资参考 5%
    private static final double WEIGHT_VIEW = 0.05;         // 热度参考 5%

    /**
     * 计算用户与岗位的匹配分数 (0-100)
     */
    public static double calculateMatchScore(UserProfile user, ExamPost post) {
        double score = 0.0;

        // 1. 专业匹配度 (30%)
        double majorScore = calculateMajorMatchScore(user.getMajor(), post.getMajorRequire(), post.getMajorCategory());
        score += majorScore * WEIGHT_MAJOR;

        // 2. 学历匹配度 (20%)
        double eduScore = calculateEducationMatchScore(user.getEducation(), post.getEducationRequire());
        score += eduScore * WEIGHT_EDUCATION;

        // 3. 应届状态匹配 (15%)
        double freshScore = calculateFreshMatchScore(user.getIsFresh(), post.getFreshRequire());
        score += freshScore * WEIGHT_FRESH;

        // 4. 地区匹配度 (15%)
        double areaScore = calculateAreaMatchScore(user.getTargetArea(), post.getArea());
        score += areaScore * WEIGHT_AREA;

        // 5. 竞争度评分 (10%) - 竞争越小分数越高
        double competitionScore = calculateCompetitionScore(post.getCompetitionLevel());
        score += competitionScore * WEIGHT_COMPETITION;

        // 6. 薪资参考 (5%)
        double salaryScore = calculateSalaryScore(post.getSalaryRange());
        score += salaryScore * WEIGHT_SALARY;

        // 7. 热度参考 (5%) - 适中最好
        double viewScore = calculateViewScore(post.getViewCount());
        score += viewScore * WEIGHT_VIEW;

        // 返回百分制分数
        return Math.min(Math.round(score * 100), 100.0);
    }

    /**
     * 专业匹配度计算
     */
    private static double calculateMajorMatchScore(String userMajor, String postMajor, String postCategory) {
        if (userMajor == null || postMajor == null) {
            return 0.5; // 信息不全给中等分数
        }

        // 1. 完全匹配
        if (userMajor.equals(postMajor)) {
            return 1.0;
        }

        // 2. 包含关系
        if (StringSimilarityUtil.containsRelation(userMajor, postMajor)) {
            return 0.9;
        }

        // 3. 字符串相似度（模糊匹配）
        double similarity = StringSimilarityUtil.calculateSimilarity(userMajor, postMajor);
        if (similarity > 0.8) {
            return 0.85; // 高度相似
        } else if (similarity > 0.6) {
            return 0.7;  // 中度相似
        }

        // 4. 专业大类匹配
        if (postCategory != null && userMajor.contains(postCategory)) {
            return 0.75;
        }

        // 5. 专业关键词匹配
        if (hasCommonKeyword(userMajor, postMajor)) {
            return 0.6;
        }

        return 0.2; // 不匹配
    }

    /**
     * 检查是否有共同关键词
     */
    private static boolean hasCommonKeyword(String major1, String major2) {
        if (major1 == null || major2 == null) return false;
        
        // 提取关键词（去除"类"、"工程"、"技术"等后缀）
        String[] keywords1 = major1.replaceAll("类|工程|技术|学", "").split("");
        String[] keywords2 = major2.replaceAll("类|工程|技术|学", "").split("");
        
        for (String k1 : keywords1) {
            for (String k2 : keywords2) {
                if (k1.equals(k2) && k1.length() >= 2) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 学历匹配度计算
     */
    private static double calculateEducationMatchScore(String userEdu, String postEdu) {
        if (userEdu == null || postEdu == null) {
            return 0.5;
        }

        // 学历等级映射
        int[] eduLevels = getEduLevel(userEdu, postEdu);
        int userLevel = eduLevels[0];
        int postLevel = eduLevels[1];

        // 完全匹配
        if (userLevel == postLevel) {
            return 1.0;
        }

        // 用户学历高于岗位要求
        if (userLevel > postLevel) {
            return 0.8; // 高学历可以报低学历要求
        }

        // 用户学历低于岗位要求
        return 0.0;
    }

    /**
     * 获取学历等级
     */
    private static int[] getEduLevel(String userEdu, String postEdu) {
        int userLevel = 0;
        int postLevel = 0;

        // 学历等级：大专<本科<硕士<博士
        if (userEdu.contains("大专")) userLevel = 1;
        else if (userEdu.contains("本科")) userLevel = 2;
        else if (userEdu.contains("硕士") || userEdu.contains("研究生")) userLevel = 3;
        else if (userEdu.contains("博士")) userLevel = 4;

        if (postEdu.contains("大专")) postLevel = 1;
        else if (postEdu.contains("本科")) postLevel = 2;
        else if (postEdu.contains("硕士") || postEdu.contains("研究生")) postLevel = 3;
        else if (postEdu.contains("博士")) postLevel = 4;

        return new int[]{userLevel, postLevel};
    }

    /**
     * 应届状态匹配
     */
    private static double calculateFreshMatchScore(Integer userFresh, Integer postFresh) {
        if (userFresh == null || postFresh == null) {
            return 0.5;
        }

        // 岗位不限应届
        if (postFresh == 0) {
            return 1.0; // 不限应届，所有人都可以报
        }

        // 岗位仅限应届
        if (postFresh == 1) {
            return userFresh == 1 ? 1.0 : 0.0; // 用户是应届就匹配，否则不匹配
        }

        return 0.5;
    }

    /**
     * 地区匹配度计算
     */
    private static double calculateAreaMatchScore(String userArea, String postArea) {
        if (userArea == null || postArea == null) {
            return 0.5;
        }

        // 完全匹配
        if (userArea.equals(postArea)) {
            return 1.0;
        }

        // 包含关系（如用户意向"北京"，岗位在"北京市海淀区"）
        if (StringSimilarityUtil.containsRelation(userArea, postArea)) {
            return 0.8;
        }

        // 字符串相似度
        double similarity = StringSimilarityUtil.calculateSimilarity(userArea, postArea);
        if (similarity > 0.5) {
            return 0.6;
        }

        return 0.3; // 不匹配但给基础分
    }

    /**
     * 竞争度评分
     */
    private static double calculateCompetitionScore(String competitionLevel) {
        if (competitionLevel == null) {
            return 0.5;
        }

        switch (competitionLevel.toLowerCase()) {
            case "low":
                return 1.0;    // 竞争小，分数高
            case "medium":
                return 0.7;    // 竞争中等
            case "high":
                return 0.4;    // 竞争大，分数低
            default:
                return 0.5;
        }
    }

    /**
     * 薪资参考评分
     */
    private static double calculateSalaryScore(String salaryRange) {
        if (salaryRange == null || salaryRange.isEmpty()) {
            return 0.5;
        }

        // 简单解析薪资范围，取平均值
        try {
            // 假设格式为 "8000-12000" 或 "8000-12000元"
            String cleaned = salaryRange.replaceAll("[^0-9-]", "");
            String[] parts = cleaned.split("-");
            if (parts.length == 2) {
                int min = Integer.parseInt(parts[0]);
                int max = Integer.parseInt(parts[1]);
                int avg = (min + max) / 2;

                // 薪资越高分数越高，但有上限
                if (avg >= 15000) return 1.0;
                if (avg >= 12000) return 0.9;
                if (avg >= 10000) return 0.8;
                if (avg >= 8000) return 0.7;
                if (avg >= 6000) return 0.6;
                return 0.5;
            }
        } catch (Exception e) {
            log.warn("解析薪资范围失败: {}", salaryRange);
        }

        return 0.5;
    }

    /**
     * 热度评分（浏览量）
     */
    private static double calculateViewScore(Integer viewCount) {
        if (viewCount == null) {
            return 0.5;
        }

        // 适中的热度最好（100-1000次浏览）
        if (viewCount >= 100 && viewCount <= 1000) {
            return 1.0;
        } else if (viewCount < 100) {
            return 0.7; // 太低可能信息不准
        } else if (viewCount <= 5000) {
            return 0.8; // 适中
        } else {
            return 0.6; // 太高可能竞争大
        }
    }

    /**
     * 获取匹配详情（用于前端展示）
     */
    public static MatchDetail getMatchDetail(UserProfile user, ExamPost post) {
        MatchDetail detail = new MatchDetail();

        detail.majorScore = calculateMajorMatchScore(user.getMajor(), post.getMajorRequire(), post.getMajorCategory());
        detail.educationScore = calculateEducationMatchScore(user.getEducation(), post.getEducationRequire());
        detail.freshScore = calculateFreshMatchScore(user.getIsFresh(), post.getFreshRequire());
        detail.areaScore = calculateAreaMatchScore(user.getTargetArea(), post.getArea());
        detail.competitionScore = calculateCompetitionScore(post.getCompetitionLevel());
        detail.salaryScore = calculateSalaryScore(post.getSalaryRange());
        detail.viewScore = calculateViewScore(post.getViewCount());

        detail.totalScore = (detail.majorScore * WEIGHT_MAJOR +
                detail.educationScore * WEIGHT_EDUCATION +
                detail.freshScore * WEIGHT_FRESH +
                detail.areaScore * WEIGHT_AREA +
                detail.competitionScore * WEIGHT_COMPETITION +
                detail.salaryScore * WEIGHT_SALARY +
                detail.viewScore * WEIGHT_VIEW) * 100;

        detail.totalScore = Math.min(Math.round(detail.totalScore), 100.0);

        return detail;
    }

    /**
     * 匹配详情类
     */
    public static class MatchDetail {
        public double majorScore;         // 专业匹配度
        public double educationScore;     // 学历匹配度
        public double freshScore;         // 应届匹配度
        public double areaScore;          // 地区匹配度
        public double competitionScore;   // 竞争度评分
        public double salaryScore;        // 薪资评分
        public double viewScore;          // 热度评分
        public double totalScore;         // 总分
    }
}
