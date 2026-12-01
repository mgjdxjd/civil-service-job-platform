// AI控制器：处理岗位解读、报考规划、智能问答、匹配度分析等AI相关请求
package com.graduation.ai.controller;

import com.graduation.ai.entity.AiChatHistory;
import com.graduation.ai.service.AiChatHistoryService;
import com.graduation.ai.service.AiService;
import com.graduation.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("")
public class AiController {

    @Autowired
    private AiService aiService;

    @Autowired
    private AiChatHistoryService chatHistoryService;

    @PostMapping("/analyze/post")
    public Result<String> analyzePost(@RequestBody Map<String, Object> requestBody) {
        try {
            Long userId = Long.parseLong(requestBody.get("userId").toString());
            String postName = requestBody.get("postName").toString();
            String major = requestBody.get("major").toString();
            String education = requestBody.get("education").toString();
            String passRate = requestBody.get("passRate").toString();
            String admissionRate = requestBody.get("admissionRate").toString();
            
            String result = aiService.analyzePost(postName, major, education, passRate, admissionRate);
            aiService.saveHistory(userId, "岗位解读：" + postName, result, "analyze_post");
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(500, "AI 岗位解读失败: " + e.getMessage());
        }
    }

    @PostMapping("/plan")
    public Result<String> generatePlan(@RequestBody Map<String, Object> requestBody) {
        try {
            Long userId = Long.parseLong(requestBody.get("userId").toString());
            String major = requestBody.get("major").toString();
            String education = requestBody.get("education").toString();
            String graduate = requestBody.get("graduate").toString();
            String area = requestBody.get("area").toString();
            String examType = requestBody.get("examType").toString();
            
            String result = aiService.generatePlan(major, education, graduate, area, examType);
            aiService.saveHistory(userId, "报考规划：" + examType, result, "plan");
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(500, "AI 报考规划失败: " + e.getMessage());
        }
    }

    @PostMapping("/chat")
    public Result<String> chat(@RequestBody Map<String, Object> requestBody) {
        try {
            Long userId = Long.parseLong(requestBody.get("userId").toString());
            String question = requestBody.get("question").toString();
            
            String result = aiService.chat(question);
            aiService.saveHistory(userId, question, result, "chat");
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(500, "AI 问答失败: " + e.getMessage());
        }
    }

    @GetMapping("/history/{userId}")
    public Result<List<AiChatHistory>> getHistory(@PathVariable Long userId) {
        List<AiChatHistory> list = chatHistoryService.lambdaQuery()
                .eq(AiChatHistory::getUserId, userId)
                .orderByDesc(AiChatHistory::getCreateTime)
                .list();
        return Result.success(list);
    }

    /**
     * 岗位匹配度分析
     */
    @PostMapping("/analyze/match")
    public Result<String> analyzeMatch(@RequestBody Map<String, Object> requestBody) {
        try {
            Long userId = Long.parseLong(requestBody.get("userId").toString());
            String userMajor = requestBody.get("userMajor").toString();
            String userEducation = requestBody.get("userEducation").toString();
            Integer userIsFresh = Integer.parseInt(requestBody.get("userIsFresh").toString());
            String postMajor = requestBody.get("postMajor").toString();
            String postEducation = requestBody.get("postEducation").toString();
            Integer postFreshRequire = Integer.parseInt(requestBody.get("postFreshRequire").toString());
            String competitionLevel = requestBody.get("competitionLevel").toString();
            
            String result = aiService.analyzeMatch(
                    userMajor, userEducation, userIsFresh,
                    postMajor, postEducation, postFreshRequire,
                    competitionLevel);
            aiService.saveHistory(userId, "匹配度分析", result, "analyze_match");
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(500, "AI 匹配分析失败: " + e.getMessage());
        }
    }

    /**
     * 备考建议生成
     */
    @PostMapping("/suggest/preparation")
    public Result<String> suggestPreparation(@RequestBody Map<String, Object> requestBody) {
        try {
            Long userId = Long.parseLong(requestBody.get("userId").toString());
            String examType = requestBody.get("examType").toString();
            String userMajor = requestBody.get("userMajor").toString();
            Integer monthsLeft = Integer.parseInt(requestBody.get("monthsLeft").toString());
            
            String result = aiService.suggestPreparation(examType, userMajor, monthsLeft);
            aiService.saveHistory(userId, "备考建议", result, "preparation_suggest");
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(500, "AI 备考建议失败: " + e.getMessage());
        }
    }

    /**
     * 岗位对比分析
     */
    @PostMapping("/post/compare")
    public Result<String> analyzePostComparison(@RequestBody Map<String, Object> requestBody) {
        try {
            Long userId = requestBody.get("userId") != null ? ((Number) requestBody.get("userId")).longValue() : 1L;
            Object postsJson = requestBody.get("posts");
            String result = aiService.analyzePostComparison(postsJson != null ? postsJson.toString() : "[]");
            aiService.saveHistory(userId, "岗位对比分析", result, "post_comparison");
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(500, "AI 岗位对比分析失败: " + e.getMessage());
        }
    }
}