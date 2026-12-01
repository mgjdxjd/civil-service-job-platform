// 统计分析控制器：提供数据统计、热门排行、趋势分析和Dashboard数据
package com.graduation.exam.controller;

import com.graduation.common.Result;
import com.graduation.exam.entity.ExamPassRate;
import com.graduation.exam.entity.ExamPost;
import com.graduation.exam.service.ExamPassRateService;
import com.graduation.exam.service.ExamPostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据统计和分析接口
 */
@RestController
@RequestMapping("/exam/statistics")
public class StatisticsController {

    @Autowired
    private ExamPostService examPostService;

    @Autowired
    private ExamPassRateService examPassRateService;

    @Autowired
    private com.graduation.exam.service.SystemNoticeService systemNoticeService;

    @Autowired
    private com.graduation.exam.service.StudyResourceService studyResourceService;

    @Autowired
    private com.graduation.exam.feign.UserFeignService userFeignService;

    /**
     * 获取综合统计数据
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Object> stats = new HashMap<>();

        // 优化点：原先 count() + list() 两次查库、在 JVM 里 groupingBy 两遍；
        // 现在 1 条 UNION ALL 聚合 SQL 同时拿到「按类型」和「按地区」的分布。
        Map<String, Long> postsByType = new LinkedHashMap<>();
        Map<String, Long> postsByArea = new LinkedHashMap<>();
        long totalPosts = 0L;
        for (Map<String, Object> row : examPostService.countDimensions()) {
            String dim = String.valueOf(row.get("dimType"));
            Object value = row.get("dimValue");
            String key = value == null ? "未填写" : String.valueOf(value);
            long cnt = row.get("cnt") instanceof Number ? ((Number) row.get("cnt")).longValue() : 0L;
            if ("type".equals(dim)) {
                postsByType.put(key, cnt);
                totalPosts += cnt;
            } else {
                postsByArea.put(key, cnt);
            }
        }

        stats.put("totalPosts", totalPosts);
        stats.put("postsByType", postsByType);
        stats.put("postsByArea", postsByArea);

        return Result.success(stats);
    }

    /**
     * 获取热门岗位排行（按收藏数）
     */
    @GetMapping("/hot-posts")
    public Result<List<Map<String, Object>>> getHotPosts(
            @RequestParam(defaultValue = "10") Integer limit
    ) {
        List<ExamPost> posts = examPostService.list();
        List<Map<String, Object>> hotPosts = new ArrayList<>();

        for (ExamPost post : posts) {
            Map<String, Object> postInfo = new HashMap<>();
            postInfo.put("postId", post.getId());
            postInfo.put("postTitle", post.getTitle());
            postInfo.put("examType", post.getExamType());
            postInfo.put("area", post.getArea());
            postInfo.put("favoriteCount", post.getFavoriteCount() == null ? 0 : post.getFavoriteCount());
            postInfo.put("viewCount", post.getViewCount() == null ? 0 : post.getViewCount());

            hotPosts.add(postInfo);
        }

        // 按收藏数排序
        hotPosts.sort((a, b) -> Integer.compare(
                (Integer) b.get("favoriteCount"),
                (Integer) a.get("favoriteCount")
        ));

        // 返回前N个
        return Result.success(hotPosts.subList(0, Math.min(limit, hotPosts.size())));
    }

    /**
     * 获取各地区岗位分布情况
     */
    @GetMapping("/area-competition")
    public Result<List<Map<String, Object>>> getAreaCompetition() {
        List<ExamPost> posts = examPostService.list();
        Map<String, List<ExamPost>> postsByArea = posts.stream()
                .collect(Collectors.groupingBy(ExamPost::getArea));

        List<Map<String, Object>> competitionData = new ArrayList<>();

        for (Map.Entry<String, List<ExamPost>> entry : postsByArea.entrySet()) {
            String area = entry.getKey();
            List<ExamPost> areaPosts = entry.getValue();

            Map<String, Object> areaInfo = new HashMap<>();
            areaInfo.put("area", area);
            areaInfo.put("postCount", areaPosts.size());

            competitionData.add(areaInfo);
        }

        return Result.success(competitionData);
    }

    /**
     * 获取通过率趋势分析
     */
    @GetMapping("/pass-rate-trend")
    public Result<Map<String, Object>> getPassRateTrend(
            @RequestParam(required = false) Long postId
    ) {
        Map<String, Object> result = new HashMap<>();

        if (postId != null) {
            // 特定岗位的通过率趋势
            List<ExamPassRate> passRates = examPassRateService.lambdaQuery()
                    .eq(ExamPassRate::getPostId, postId)
                    .orderByAsc(ExamPassRate::getExamYear)
                    .list();

            result.put("postId", postId);
            result.put("trend", passRates);
        } else {
            // 整体通过率趋势（按年份聚合）
            List<ExamPassRate> allRates = examPassRateService.list();

            Map<Integer, List<ExamPassRate>> ratesByYear = allRates.stream()
                    .collect(Collectors.groupingBy(ExamPassRate::getExamYear));

            Map<Integer, Double> avgPassRateByYear = new TreeMap<>();
            for (Map.Entry<Integer, List<ExamPassRate>> entry : ratesByYear.entrySet()) {
                Integer year = entry.getKey();
                List<ExamPassRate> rates = entry.getValue();

                double avgRate = rates.stream()
                        .filter(r -> r.getPassRate() != null)
                        .mapToDouble(ExamPassRate::getPassRate)
                        .average()
                        .orElse(0);

                avgPassRateByYear.put(year, Math.round(avgRate * 100.0) / 100.0);
            }

            result.put("overallTrend", avgPassRateByYear);
        }

        return Result.success(result);
    }



    /**
     * 获取Dashboard数据（首页统计）
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboard() {
        Map<String, Object> dashboard = new HashMap<>();

        // 总岗位数
        dashboard.put("totalPosts", examPostService.count());

        // 按考试类型统计
        List<ExamPost> allPosts = examPostService.list();
        Map<String, Long> postsByType = allPosts.stream()
                .collect(Collectors.groupingBy(ExamPost::getExamType, Collectors.counting()));
        dashboard.put("postsByType", postsByType);

        // 总浏览量
        long totalViews = allPosts.stream()
                .mapToLong(p -> p.getViewCount() == null ? 0 : p.getViewCount())
                .sum();
        dashboard.put("totalViews", totalViews);

        // 总收藏数
        long totalFavorites = allPosts.stream()
                .mapToLong(p -> p.getFavoriteCount() == null ? 0 : p.getFavoriteCount())
                .sum();
        dashboard.put("totalFavorites", totalFavorites);

        // 热门岗位TOP5
        List<Map<String, Object>> hotPosts = new ArrayList<>();
        List<ExamPost> sortedPosts = new ArrayList<>(allPosts);
        sortedPosts.sort((a, b) -> Integer.compare(
                b.getFavoriteCount() == null ? 0 : b.getFavoriteCount(),
                a.getFavoriteCount() == null ? 0 : a.getFavoriteCount()
        ));
        
        for (int i = 0; i < Math.min(5, sortedPosts.size()); i++) {
            ExamPost post = sortedPosts.get(i);
            Map<String, Object> postInfo = new HashMap<>();
            postInfo.put("postId", post.getId());
            postInfo.put("title", post.getTitle());
            postInfo.put("favoriteCount", post.getFavoriteCount() == null ? 0 : post.getFavoriteCount());
            hotPosts.add(postInfo);
        }
        dashboard.put("topPosts", hotPosts);

        return Result.success(dashboard);
    }

    /**
     * 获取综合统计数据（管理后台Dashboard用）
     */
    @GetMapping("/comprehensive")
    public Result<Map<String, Object>> getComprehensiveStats() {
        Map<String, Object> stats = new HashMap<>();

        // 获取所有岗位
        List<ExamPost> allPosts = examPostService.list();
        
        // 总岗位数
        stats.put("totalPosts", allPosts.size());
        
        // 总用户数（通过Feign调用user-service）
        try {
            Result<Long> userCountResult = userFeignService.getUserCount();
            if (userCountResult != null && userCountResult.getCode() == 200) {
                stats.put("totalUsers", userCountResult.getData());
            } else {
                stats.put("totalUsers", 0L);
            }
        } catch (Exception e) {
            stats.put("totalUsers", 0L);
        }
        
        // 公告总数
        long totalNotices = systemNoticeService.count();
        stats.put("totalNotices", totalNotices);
        
        // 资源总数
        long totalResources = studyResourceService.count();
        stats.put("totalResources", totalResources);
        
        // 总浏览量
        long totalViews = allPosts.stream()
                .mapToLong(p -> p.getViewCount() == null ? 0 : p.getViewCount())
                .sum();
        stats.put("totalViews", totalViews);
        
        // 总收藏数
        long totalFavorites = allPosts.stream()
                .mapToLong(p -> p.getFavoriteCount() == null ? 0 : p.getFavoriteCount())
                .sum();
        stats.put("totalFavorites", totalFavorites);
        
        // 按考试类型统计
        Map<String, Long> postsByType = allPosts.stream()
                .collect(Collectors.groupingBy(ExamPost::getExamType, Collectors.counting()));
        stats.put("postsByType", postsByType);
        
        // 按地区统计
        Map<String, Long> postsByArea = allPosts.stream()
                .collect(Collectors.groupingBy(ExamPost::getArea, Collectors.counting()));
        stats.put("postsByArea", postsByArea);
        
        // 生成近7天的模拟数据（用于图表展示）
        List<String> dates = new ArrayList<>();
        List<Integer> postData = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        
        for (int i = 6; i >= 0; i--) {
            calendar.add(Calendar.DAY_OF_MONTH, -i);
            dates.add((calendar.get(Calendar.MONTH) + 1) + "月" + calendar.get(Calendar.DAY_OF_MONTH) + "日");
            // 模拟数据：随机生成20-100之间的数值
            postData.add(20 + (int)(Math.random() * 80));
        }
        
        stats.put("dates", dates);
        stats.put("postGrowthData", postData);

        return Result.success(stats);
    }
}
