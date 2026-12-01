// 考试岗位控制器：处理岗位查询、智能推荐、预测分析和竞争度评估
package com.graduation.exam.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.common.Result;
import com.graduation.exam.entity.ExamPassRate;
import com.graduation.exam.entity.ExamPost;
import com.graduation.exam.entity.SysUser;
import com.graduation.exam.feign.UserFeignService;
import com.graduation.exam.service.ExamPassRateService;
import com.graduation.exam.service.ExamPostService;
import com.graduation.exam.service.PredictService;
import com.graduation.exam.service.RecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/exam/post")
public class ExamPostController {

    @Autowired
    private ExamPostService examPostService;
    @Autowired
    private ExamPassRateService examPassRateService;
    @Autowired
    private UserFeignService userFeignService;
    @Autowired
    private RecommendService recommendService;
    @Autowired
    private PredictService predictService;

    /**
     * 获取岗位列表（支持分页）
     */
    @GetMapping("/list")
    public Result<IPage<ExamPost>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String examType,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String education,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) Integer freshRequire) {

        Page<ExamPost> pageParam = new Page<>(page, size);

        IPage<ExamPost> result = examPostService.lambdaQuery()
                .eq(examType != null && !examType.isEmpty(), ExamPost::getExamType, examType)
                .and(keyword != null && !keyword.isEmpty(), wrapper ->
                        wrapper.like(ExamPost::getTitle, keyword)
                                .or()
                                .like(ExamPost::getMajorRequire, keyword))
                .eq(education != null && !education.isEmpty(), ExamPost::getEducationRequire, education)
                .eq(area != null && !area.isEmpty(), ExamPost::getArea, area)
                .eq(freshRequire != null, ExamPost::getFreshRequire, freshRequire)
                .orderByDesc(ExamPost::getCreateTime)
                .page(pageParam);

        return Result.success(result);
    }

    /**
     * 获取岗位详情（自动增加浏览量）
     */
    @GetMapping("/{id}")
    public Result<ExamPost> detail(@PathVariable Long id) {
        ExamPost post = examPostService.getById(id);
        if (post != null) {
            // 增加浏览量
            post.setViewCount(post.getViewCount() == null ? 1 : post.getViewCount() + 1);
            examPostService.updateById(post);
            return Result.success(post);
        }
        return Result.error(404, "岗位不存在");
    }

    /**
     * 获取上岸率趋势
     */
    @GetMapping("/pass-rate/{postId}")
    public Result<List<ExamPassRate>> getPassRateTrend(@PathVariable Long postId) {
        return Result.success(examPassRateService.lambdaQuery()
                .eq(ExamPassRate::getPostId, postId)
                .orderByAsc(ExamPassRate::getExamYear)
                .list());
    }

    /**
     * 测试 Feign 调用
     */
    @GetMapping("/test-feign/{userId}")
    public Result<SysUser> testFeign(@PathVariable Long userId) {
        return userFeignService.getUserInfo(userId);
    }

    /**
     * 智能推荐
     */
    @GetMapping("/recommend/{userId}")
    public Result<Map<String, List<ExamPost>>> recommend(@PathVariable Long userId) {
        try {
            return Result.success(recommendService.recommend(userId));
        } catch (Exception e) {
            return Result.error(500, "推荐服务暂时不可用，请稍后重试");
        }
    }

    /**
     * 岗位预测
     */
    @GetMapping("/predict/{postId}")
    public Result<Map<String, Object>> predict(@PathVariable Long postId) {
        return Result.success(predictService.predict(postId));
    }

    /**
     * 获取统计数据（支持前端分页查询）
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        try {
            // 优化点：原先 count() + 3 次全表 list() 共 4 次查库、再在 JVM 里分组求和；
            // 现在压成 2 条聚合 SQL：1 条汇总 + 1 条 UNION ALL 分组。
            Map<String, Object> summary = examPostService.summary();
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalPosts", toLong(summary.get("totalPosts")));
            stats.put("totalViews", toLong(summary.get("totalViews")));
            stats.put("totalFavorites", toLong(summary.get("totalFavorites")));

            Map<String, Long> byType = new LinkedHashMap<>();
            Map<String, Long> byArea = new LinkedHashMap<>();
            for (Map<String, Object> row : examPostService.countDimensions()) {
                String dim = String.valueOf(row.get("dimType"));
                Object value = row.get("dimValue");
                String key = value == null ? "未填写" : String.valueOf(value);
                long cnt = toLong(row.get("cnt"));
                if ("type".equals(dim)) {
                    byType.put(key, cnt);
                } else {
                    byArea.put(key, cnt);
                }
            }
            stats.put("byType", byType);
            stats.put("byArea", byArea);

            return Result.success(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(500, "统计服务暂时不可用: " + e.getMessage());
        }
    }

    /** 聚合结果统一取 long，兼容 COUNT/SUM 返回的 Long 与 BigDecimal */
    private static long toLong(Object value) {
        return value instanceof Number ? ((Number) value).longValue() : 0L;
    }

    /**
     * 获取热门岗位排行（按收藏数）
     */
    @GetMapping("/hot-posts")
    public Result<List<ExamPost>> getHotPosts(
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String examType) {
        List<ExamPost> posts = examPostService.lambdaQuery()
                .eq(examType != null && !examType.isEmpty(), ExamPost::getExamType, examType)
                .orderByDesc(ExamPost::getFavoriteCount)
                .last("LIMIT " + limit)
                .list();
        return Result.success(posts);
    }

    /**
     * 更新岗位收藏数
     */
    @PostMapping("/update-favorite-count/{postId}")
    public Result<String> updateFavoriteCount(@PathVariable Long postId) {
        ExamPost post = examPostService.getById(postId);
        if (post != null) {
            examPostService.updateById(post);
            return Result.success("更新成功");
        }
        return Result.error(404, "岗位不存在");
    }

    /**
     * 岗位竞争度分析
     */
    @GetMapping("/competition/{postId}")
    public Result<Map<String, Object>> analyzeCompetition(@PathVariable Long postId) {
        ExamPost post = examPostService.getById(postId);
        if (post == null) {
            return Result.error(404, "岗位不存在");
        }

        Map<String, Object> competition = new HashMap<>();
        competition.put("postId", postId);
        competition.put("viewCount", post.getViewCount());
        competition.put("favoriteCount", post.getFavoriteCount());
        competition.put("postCount", post.getPostCount());

        // 计算竞争指数（浏览量/招录人数）
        double competitionIndex = post.getPostCount() != null && post.getPostCount() > 0
                ? (double) (post.getViewCount() == null ? 0 : post.getViewCount()) / post.getPostCount()
                : 0;
        competition.put("competitionIndex", Math.round(competitionIndex * 100.0) / 100.0);

        // 判断竞争程度
        String level;
        if (competitionIndex > 100) {
            level = "high";
        } else if (competitionIndex > 50) {
            level = "medium";
        } else {
            level = "low";
        }
        competition.put("competitionLevel", level);

        // 更新岗位的竞争程度
        post.setCompetitionLevel(level);
        examPostService.updateById(post);

        return Result.success(competition);
    }

    /**
     * 岗位对比功能（POST方式）
     */
    @PostMapping("/compare")
    public Result<Map<String, Object>> comparePosts(
            @RequestBody List<Long> postIds) {
        if (postIds == null || postIds.isEmpty()) {
            return Result.error(400, "请选择要对比的岗位");
        }

        if (postIds.size() > 5) {
            return Result.error(400, "最多只能对比5个岗位");
        }

        List<Map<String, Object>> comparison = new ArrayList<>();
        List<String> recommendations = new ArrayList<>();
        
        for (Long postId : postIds) {
            ExamPost post = examPostService.getById(postId);
            if (post != null) {
                Map<String, Object> postData = new HashMap<>();
                postData.put("id", post.getId());
                postData.put("title", post.getTitle());
                postData.put("examType", post.getExamType());
                postData.put("unitName", post.getUnitName());
                postData.put("majorRequire", post.getMajorRequire());
                postData.put("educationRequire", post.getEducationRequire());
                postData.put("freshRequire", post.getFreshRequire());
                postData.put("area", post.getArea());
                postData.put("postCount", post.getPostCount());
                postData.put("salaryRange", post.getSalaryRange());
                postData.put("viewCount", post.getViewCount());
                postData.put("favoriteCount", post.getFavoriteCount());
                postData.put("competitionLevel", post.getCompetitionLevel());
                comparison.add(postData);
                
                // 生成推荐建议
                double competitionIndex = post.getPostCount() != null && post.getPostCount() > 0
                        ? (double) (post.getViewCount() == null ? 0 : post.getViewCount()) / post.getPostCount()
                        : 0;
                
                int score = competitionIndex < 50 ? 5 :
                           competitionIndex < 100 ? 4 :
                           competitionIndex < 150 ? 3 : 2;
                
                String reason = competitionIndex < 50 ? "竞争较小，上岸概率高" :
                               competitionIndex < 100 ? "竞争适中，值得尝试" :
                               competitionIndex < 150 ? "竞争激烈，需充分准备" : "竞争非常激烈，建议慎重考虑";
                
                Map<String, Object> recommendation = new HashMap<>();
                recommendation.put("postId", postId);
                recommendation.put("score", score);
                recommendation.put("reason", reason);
                recommendations.add((String) recommendation.get("reason"));
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("posts", comparison);
        result.put("recommendations", recommendations);
        result.put("analysis", new ArrayList<String>());
        
        return Result.success(result);
    }

    /**
     * 同步岗位收藏数（定时任务或手动触发）
     */
    @PostMapping("/sync-favorite-count/{postId}")
    public Result<String> syncFavoriteCount(@PathVariable Long postId) {
        ExamPost post = examPostService.getById(postId);
        if (post == null) {
            return Result.error(404, "岗位不存在");
        }

        // 通过Feign调用user-service获取实际收藏数
        try {
            Result<Long> countResult = userFeignService.getPostFavoriteCount(postId);
            if (countResult.getCode() == 200 && countResult.getData() != null) {
                post.setFavoriteCount(countResult.getData().intValue());
                examPostService.updateById(post);
                return Result.success("同步成功");
            }
        } catch (Exception e) {
            return Result.error(500, "同步失败: " + e.getMessage());
        }

        return Result.error(500, "同步失败");
    }
}
