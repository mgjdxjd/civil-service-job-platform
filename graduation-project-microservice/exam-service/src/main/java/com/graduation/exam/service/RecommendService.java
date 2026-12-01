package com.graduation.exam.service;

import com.graduation.common.Result;
import com.graduation.exam.entity.ExamPassRate;
import com.graduation.exam.entity.ExamPost;
import com.graduation.exam.entity.UserProfile;
import com.graduation.exam.feign.UserFeignService;
import com.graduation.exam.util.AlgorithmUtils;
import com.graduation.exam.util.MatchScoreCalculator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RecommendService {
    @Autowired
    private ExamPostService examPostService;
    @Autowired
    private ExamPassRateService examPassRateService;
    @Autowired
    private UserFeignService userFeignService;

    /**
     * 基于用户个人资料计算推荐匹配度
     * 使用多因素加权匹配算法
     */
    public int calculateScore(UserProfile profile, ExamPost post) {
        double score = MatchScoreCalculator.calculateMatchScore(profile, post);
        return (int) score;
    }

    /**
     * 获取匹配详情（用于前端展示各项匹配度）
     */
    public MatchScoreCalculator.MatchDetail getMatchDetail(UserProfile profile, ExamPost post) {
        return MatchScoreCalculator.getMatchDetail(profile, post);
    }

    /**
     * 为指定用户推荐岗位列表（带匹配详情）
     */
    public List<Map<String, Object>> recommendWithDetails(Long userId) {
        Result<UserProfile> profileResult = null;
        try {
            profileResult = userFeignService.getUserProfile(userId);
        } catch (Exception e) {
            log.error("[Recommend] 调用 user-service 失败", e);
            return new ArrayList<>();
        }

        if (profileResult == null || profileResult.getData() == null) {
            log.warn("[Recommend] 用户无个人资料, userId={}", userId);
            return new ArrayList<>();
        }

        UserProfile profile = profileResult.getData();
        List<ExamPost> allPosts = examPostService.list();
        if (allPosts == null || allPosts.isEmpty()) return new ArrayList<>();

        List<Map<String, Object>> resultList = new ArrayList<>();
        for (ExamPost post : allPosts) {
            double score = MatchScoreCalculator.calculateMatchScore(profile, post);
            MatchScoreCalculator.MatchDetail detail = MatchScoreCalculator.getMatchDetail(profile, post);
            Map<String, Object> difficulty = AlgorithmUtils.evaluatePostDifficulty(
                    post.getViewCount(), post.getPostCount(), null, 
                    convertEduToLevel(post.getEducationRequire()),
                    post.getMajorRequire() != null && !post.getMajorRequire().contains("不限") ? 1 : 0
            );

            Map<String, Object> item = new HashMap<>();
            item.put("post", post);
            item.put("matchScore", score);
            item.put("matchDetail", detail);
            item.put("difficulty", difficulty);
            resultList.add(item);
        }

        resultList.sort((a, b) -> {
            double scoreA = (double) a.get("matchScore");
            double scoreB = (double) b.get("matchScore");
            return Double.compare(scoreB, scoreA);
        });

        return resultList;
    }

    /**
     * 学历转等级（用于难度评估）
     */
    private Integer convertEduToLevel(String education) {
        if (education == null) return 3;
        if (education.contains("大专") || education.contains("专科")) return 1;
        if (education.contains("本科")) return 2;
        if (education.contains("硕士")) return 4;
        if (education.contains("博士")) return 5;
        return 3;
    }

    /**
     * 旧版专业匹配逻辑（保留作为备用）
     */
    private boolean isSameCategory(String userMajor, String postCategory) {
        return userMajor != null && userMajor.length() >= 2 && postCategory != null && postCategory.startsWith(userMajor.substring(0, 2));
    }

    /**
     * 获取推荐岗位列表
     */
    public Map<String, List<ExamPost>> recommend(Long userId) {
        Result<UserProfile> profileResult = null;
        try {
            profileResult = userFeignService.getUserProfile(userId);
        } catch (Exception e) {
            log.error("[Recommend] 调用 user-service 失败", e);
            return new HashMap<>();
        }

        if (profileResult == null || profileResult.getData() == null) {
            log.warn("[Recommend] 用户无个人资料, userId={}", userId);
            return new HashMap<>();
        }

        UserProfile profile = profileResult.getData();
        List<ExamPost> allPosts = examPostService.list();
        if (allPosts == null || allPosts.isEmpty()) return new HashMap<>();

        List<PostWithScore> scoredList = new ArrayList<>();
        for (ExamPost post : allPosts) {
            scoredList.add(new PostWithScore(post, calculateScore(profile, post)));
        }
        scoredList.sort((a, b) -> b.score - a.score);

        Map<String, List<ExamPost>> resultMap = new LinkedHashMap<>();
        resultMap.put("exactRecommend", scoredList.stream().filter(ps -> ps.score >= 70).map(ps -> ps.post).collect(Collectors.toList()));
        resultMap.put("approxRecommend", scoredList.stream().filter(ps -> ps.score >= 50 && ps.score < 70).map(ps -> ps.post).collect(Collectors.toList()));
        resultMap.put("backupRecommend", scoredList.stream().filter(ps -> ps.score < 50).map(ps -> ps.post).collect(Collectors.toList()));
        return resultMap;
    }

    /**
     * 获取相似岗位推荐
     */
    public List<Map<String, Object>> recommendSimilarPosts(Long postId, int topN) {
        ExamPost targetPost = examPostService.getById(postId);
        if (targetPost == null) {
            log.warn("[Recommend] 目标岗位不存在, postId={}", postId);
            return new ArrayList<>();
        }

        List<ExamPost> allPosts = examPostService.list();
        return AlgorithmUtils.recommendSimilarPosts(targetPost, allPosts, topN);
    }

    /**
     * 计算岗位难度评估
     */
    public Map<String, Object> evaluatePostDifficulty(Long postId) {
        ExamPost post = examPostService.getById(postId);
        if (post == null) {
            log.warn("[Recommend] 岗位不存在, postId={}", postId);
            return new HashMap<>();
        }

        return AlgorithmUtils.evaluatePostDifficulty(
                post.getViewCount(), post.getPostCount(), null,
                convertEduToLevel(post.getEducationRequire()),
                post.getMajorRequire() != null && !post.getMajorRequire().contains("不限") ? 1 : 0
        );
    }

    /**
     * 预测报考成功概率
     */
    public double predictSuccessRate(Long userId, Long postId) {
        Result<UserProfile> profileResult = null;
        try {
            profileResult = userFeignService.getUserProfile(userId);
        } catch (Exception e) {
            log.error("[Recommend] 调用 user-service 失败", e);
            return 0;
        }

        if (profileResult == null || profileResult.getData() == null) {
            return 0;
        }

        ExamPost post = examPostService.getById(postId);
        if (post == null) {
            return 0;
        }

        UserProfile profile = profileResult.getData();
        double matchScore = MatchScoreCalculator.calculateMatchScore(profile, post);
        
        Map<String, Object> difficulty = evaluatePostDifficulty(postId);
        int competitionLevel = (Integer) difficulty.getOrDefault("level", 3);
        
        return AlgorithmUtils.predictExamSuccessRate(matchScore, competitionLevel, 50, 0);
    }

    /**
     * 生成学习路径规划
     */
    public Map<String, Object> generateStudyPath(int currentLevel, int targetLevel, double dailyHours) {
        return AlgorithmUtils.generateStudyPath(currentLevel, targetLevel, dailyHours);
    }

    /**
     * 预测学习完成时间
     */
    public double predictCompletionDays(double completedHours, double totalHours, 
                                        double avgDailyHours, double efficiencyRate) {
        return AlgorithmUtils.predictCompletionDays(completedHours, totalHours, avgDailyHours, efficiencyRate);
    }

    private static class PostWithScore {
        ExamPost post;
        int score;
        PostWithScore(ExamPost post, int score) { 
            this.post = post; 
            this.score = score; 
        }
    }
}