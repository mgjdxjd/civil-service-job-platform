// 算法工具类：提供热门关键词统计、岗位难度评估、相似度计算等推荐算法
package com.graduation.exam.util;

import com.graduation.exam.entity.ExamPost;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 算法工具类
 * 提供多种数据挖掘和推荐算法
 */
@Slf4j
@Component
public class AlgorithmUtils {

    /**
     * 热门搜索词统计（TF-IDF变体）
     * 计算每个搜索词的权重，考虑频率和时间衰减
     *
     * @param searchRecords 搜索记录列表，格式：[{keyword, count, timestamp}, ...]
     * @return 按权重排序的热门词列表
     */
    public static List<Map<String, Object>> calculateHotKeywords(List<Map<String, Object>> searchRecords) {
        if (searchRecords == null || searchRecords.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, Double> keywordScores = new HashMap<>();
        long currentTime = System.currentTimeMillis();
        double halfLife = 7 * 24 * 60 * 60 * 1000L; // 7天半衰期

        // 计算每个关键词的分数（考虑时间衰减）
        for (Map<String, Object> record : searchRecords) {
            String keyword = (String) record.get("keyword");
            int count = (Integer) record.getOrDefault("count", 1);
            long timestamp = (Long) record.getOrDefault("timestamp", currentTime);

            // 时间衰减因子：越近的搜索权重越高
            double decayFactor = Math.exp(-Math.log(2) * (currentTime - timestamp) / halfLife);
            double score = count * decayFactor;

            keywordScores.merge(keyword, score, Double::sum);
        }

        // 按分数排序
        return keywordScores.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("keyword", entry.getKey());
                    result.put("score", Math.round(entry.getValue() * 100) / 100.0);
                    return result;
                })
                .sorted((a, b) -> Double.compare((Double) b.get("score"), (Double) a.get("score")))
                .collect(Collectors.toList());
    }

    /**
     * 学习进度预测算法
     * 根据历史学习记录预测完成时间
     *
     * @param completedHours   已完成学习时长（小时）
     * @param totalHours       总学习时长（小时）
     * @param avgDailyHours    平均每日学习时长（小时）
     * @param efficiencyRate   学习效率系数（0-1）
     * @return 预测完成天数
     */
    public static double predictCompletionDays(double completedHours, double totalHours,
                                               double avgDailyHours, double efficiencyRate) {
        if (completedHours >= totalHours) {
            return 0;
        }
        if (avgDailyHours <= 0 || efficiencyRate <= 0) {
            return -1; // 无法预测
        }

        double remainingHours = totalHours - completedHours;
        double effectiveDailyHours = avgDailyHours * efficiencyRate;
        
        // 添加波动系数，考虑学习状态变化
        double fluctuation = 0.8 + Math.random() * 0.4; // 0.8-1.2
        
        return Math.ceil(remainingHours / (effectiveDailyHours * fluctuation));
    }

    /**
     * 岗位难度评估算法
     * 综合评估岗位竞争难度等级
     *
     * @param viewCount     浏览量
     * @param recruitNum    招录人数
     * @param applyCount    报名人数（预估）
     * @param educationReq  学历要求（1-5等级）
     * @param majorLimit    是否限制专业（0否/1是）
     * @return 难度等级（1-5星）和难度描述
     */
    public static Map<String, Object> evaluatePostDifficulty(Integer viewCount, Integer recruitNum,
                                                             Integer applyCount, Integer educationReq,
                                                             Integer majorLimit) {
        Map<String, Object> result = new HashMap<>();
        
        // 默认值处理
        viewCount = viewCount != null ? viewCount : 0;
        recruitNum = recruitNum != null ? recruitNum : 1;
        applyCount = applyCount != null ? applyCount : viewCount / 5; // 预估报名人数
        educationReq = educationReq != null ? educationReq : 3;
        majorLimit = majorLimit != null ? majorLimit : 0;

        // 计算各维度分数
        double competitionScore = calculateCompetitionScore(viewCount, recruitNum, applyCount);
        double barrierScore = calculateBarrierScore(educationReq, majorLimit);
        
        // 综合难度分数（竞争度60% + 门槛40%）
        double totalScore = competitionScore * 0.6 + barrierScore * 0.4;
        
        // 转换为星级（1-5）
        int difficultyLevel = convertToLevel(totalScore);
        
        result.put("level", difficultyLevel);
        result.put("description", getDifficultyDescription(difficultyLevel));
        result.put("competitionScore", Math.round(competitionScore * 100) / 100.0);
        result.put("barrierScore", Math.round(barrierScore * 100) / 100.0);
        result.put("totalScore", Math.round(totalScore * 100) / 100.0);
        
        return result;
    }

    /**
     * 计算竞争分数
     */
    private static double calculateCompetitionScore(int viewCount, int recruitNum, int applyCount) {
        if (recruitNum <= 0) recruitNum = 1;
        
        // 报录比（报名人数/招录人数）
        double ratio = (double) applyCount / recruitNum;
        
        // 热度系数
        double popularity = Math.min((double) viewCount / 1000, 1);
        
        // 综合竞争分数（报录比权重70%，热度30%）
        double ratioScore = Math.min(ratio / 200, 1); // 报录比超过200视为极高竞争
        double popularityScore = popularity;
        
        return ratioScore * 0.7 + popularityScore * 0.3;
    }

    /**
     * 计算门槛分数
     */
    private static double calculateBarrierScore(int educationReq, int majorLimit) {
        // 学历门槛：1=大专及以下(低), 2=本科(中), 3=本科及以上(中高), 4=硕士(高), 5=博士(极高)
        double eduScore = (double) (educationReq - 1) / 4;
        
        // 专业限制：0=不限(低), 1=限制(高)
        double majorScore = majorLimit == 1 ? 0.6 : 0.2;
        
        return (eduScore + majorScore) / 2;
    }

    /**
     * 将分数转换为难度等级
     */
    private static int convertToLevel(double score) {
        if (score < 0.2) return 1;
        if (score < 0.4) return 2;
        if (score < 0.6) return 3;
        if (score < 0.8) return 4;
        return 5;
    }

    /**
     * 获取难度描述
     */
    private static String getDifficultyDescription(int level) {
        switch (level) {
            case 1: return "⭐ 入门难度 - 竞争较小，适合新手";
            case 2: return "⭐⭐ 简单难度 - 竞争适中，机会较大";
            case 3: return "⭐⭐⭐ 中等难度 - 有一定竞争，需认真准备";
            case 4: return "⭐⭐⭐⭐ 较难难度 - 竞争激烈，需充分准备";
            case 5: return "⭐⭐⭐⭐⭐ 困难难度 - 竞争非常激烈，建议慎重";
            default: return "未知难度";
        }
    }

    /**
     * 基于内容的岗位相似度推荐算法
     * 计算两个岗位的相似度
     *
     * @param post1 岗位1
     * @param post2 岗位2
     * @return 相似度分数（0-1）
     */
    public static double calculatePostSimilarity(ExamPost post1, ExamPost post2) {
        double score = 0.0;
        int weightSum = 0;

        // 地区相似度（权重30%）
        if (post1.getArea() != null && post2.getArea() != null) {
            score += post1.getArea().equals(post2.getArea()) ? 0.3 : 0.15;
            weightSum += 30;
        }

        // 招录单位相似度（权重25%）
        if (post1.getUnitName() != null && post2.getUnitName() != null) {
            boolean sameUnit = post1.getUnitName().equals(post2.getUnitName());
            score += sameUnit ? 0.25 : (post1.getUnitName().contains(post2.getUnitName()) ? 0.15 : 0.05);
            weightSum += 25;
        }

        // 专业要求相似度（权重25%）
        if (post1.getMajorRequire() != null && post2.getMajorRequire() != null) {
            score += calculateStringSimilarity(post1.getMajorRequire(), post2.getMajorRequire()) * 0.25;
            weightSum += 25;
        }

        // 学历要求相似度（权重15%）
        if (post1.getEducationRequire() != null && post2.getEducationRequire() != null) {
            score += post1.getEducationRequire().equals(post2.getEducationRequire()) ? 0.15 : 0.07;
            weightSum += 15;
        }

        // 考试类型相似度（权重5%）
        if (post1.getExamType() != null && post2.getExamType() != null) {
            score += post1.getExamType().equals(post2.getExamType()) ? 0.05 : 0.02;
            weightSum += 5;
        }

        return weightSum > 0 ? score * (100.0 / weightSum) : 0.0;
    }

    /**
     * 字符串相似度计算（简化版Jaccard相似度）
     */
    private static double calculateStringSimilarity(String s1, String s2) {
        if (s1 == null || s2 == null) return 0.0;
        
        Set<String> set1 = new HashSet<>(Arrays.asList(s1.split("\\s*,\\s*")));
        Set<String> set2 = new HashSet<>(Arrays.asList(s2.split("\\s*,\\s*")));
        
        if (set1.isEmpty() && set2.isEmpty()) return 1.0;
        if (set1.isEmpty() || set2.isEmpty()) return 0.0;
        
        // 计算交集
        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);
        
        // 计算并集
        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);
        
        return (double) intersection.size() / union.size();
    }

    /**
     * 基于相似度的岗位推荐
     * 找出与目标岗位最相似的N个岗位
     *
     * @param targetPost 目标岗位
     * @param allPosts   所有岗位列表
     * @param topN       返回数量
     * @return 按相似度排序的岗位列表
     */
    public static List<Map<String, Object>> recommendSimilarPosts(ExamPost targetPost,
                                                                  List<ExamPost> allPosts,
                                                                  int topN) {
        if (targetPost == null || allPosts == null || allPosts.isEmpty()) {
            return new ArrayList<>();
        }

        return allPosts.stream()
                .filter(post -> !post.getId().equals(targetPost.getId()))
                .map(post -> {
                    Map<String, Object> result = new HashMap<>();
                    double similarity = calculatePostSimilarity(targetPost, post);
                    result.put("post", post);
                    result.put("similarity", Math.round(similarity * 100) / 100.0);
                    return result;
                })
                .sorted((a, b) -> Double.compare((Double) b.get("similarity"), (Double) a.get("similarity")))
                .limit(topN)
                .collect(Collectors.toList());
    }

    /**
     * 学习路径规划算法
     * 根据用户水平和目标生成最优学习路径
     *
     * @param currentLevel 当前水平（1-5）
     * @param targetLevel  目标水平（1-5）
     * @param dailyHours   每日学习时长（小时）
     * @return 学习路径规划
     */
    public static Map<String, Object> generateStudyPath(int currentLevel, int targetLevel, double dailyHours) {
        Map<String, Object> result = new HashMap<>();
        
        if (currentLevel >= targetLevel) {
            result.put("message", "当前水平已达到或超过目标水平");
            result.put("path", new ArrayList<>());
            return result;
        }

        List<Map<String, Object>> path = new ArrayList<>();
        int totalDays = 0;

        // 定义各阶段学习内容
        String[][] stages = {
            {"基础巩固", "行测基础知识点梳理", "申论写作框架学习"},
            {"专项提升", "数量关系专项突破", "资料分析速算技巧", "逻辑判断强化"},
            {"真题实战", "历年真题套卷练习", "模拟考试训练"},
            {"冲刺阶段", "高频错题复盘", "考前押题预测"}
        };

        int startStage = Math.min(currentLevel - 1, stages.length - 1);
        int endStage = Math.min(targetLevel - 1, stages.length - 1);

        for (int i = startStage; i <= endStage; i++) {
            Map<String, Object> stage = new HashMap<>();
            stage.put("stage", stages[i][0]);
            
            List<String> contents = new ArrayList<>();
            for (int j = 1; j < stages[i].length; j++) {
                contents.add(stages[i][j]);
            }
            stage.put("contents", contents);
            
            // 预估每个阶段所需天数（根据每日学习时长调整）
            int days = (int) Math.ceil((3 + i * 2) * 7 / dailyHours);
            stage.put("estimatedDays", days);
            stage.put("startDay", totalDays + 1);
            stage.put("endDay", totalDays + days);
            
            totalDays += days;
            path.add(stage);
        }

        result.put("totalDays", totalDays);
        result.put("dailyHours", dailyHours);
        result.put("path", path);
        result.put("message", String.format("预计需要%d天完成学习路径", totalDays));

        return result;
    }

    /**
     * 报考概率预测算法
     * 基于历史数据预测用户报考成功概率
     *
     * @param matchScore    匹配分数（0-100）
     * @param competitionLevel 竞争等级（1-5）
     * @param studyProgress 学习进度（0-100）
     * @param examExperience 考试经验（0-5次）
     * @return 预测概率（0-100%）
     */
    public static double predictExamSuccessRate(double matchScore, int competitionLevel,
                                                double studyProgress, int examExperience) {
        // 匹配度权重40%
        double matchContribution = (matchScore / 100) * 0.4;
        
        // 竞争难度权重25%（难度越低，概率越高）
        double competitionContribution = ((6 - competitionLevel) / 5.0) * 0.25;
        
        // 学习进度权重20%
        double progressContribution = (studyProgress / 100) * 0.2;
        
        // 考试经验权重15%（经验越多，概率越高）
        double experienceContribution = Math.min(examExperience / 5.0, 1) * 0.15;
        
        // 综合概率
        double baseProbability = matchContribution + competitionContribution + 
                                progressContribution + experienceContribution;
        
        // 添加随机波动（±5%）
        double fluctuation = (Math.random() - 0.5) * 0.1;
        
        // 确保概率在0-100%之间
        return Math.max(0, Math.min(100, (baseProbability + fluctuation) * 100));
    }
}