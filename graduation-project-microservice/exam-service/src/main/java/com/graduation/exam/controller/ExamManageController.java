// 考试管理控制器：提供岗位增删改和匹配度分析功能
package com.graduation.exam.controller;

import com.graduation.common.Result;
import com.graduation.exam.entity.ExamPost;
import com.graduation.exam.service.ExamPostService;
import com.graduation.exam.service.RecommendService;
import com.graduation.exam.util.MatchScoreCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/exam/manage")
public class ExamManageController {

    @Autowired
    private ExamPostService examPostService;

    @Autowired
    private RecommendService recommendService;

    // 新增岗位
    @PostMapping("/post")
    public Result<String> addPost(@RequestBody ExamPost post) {
        examPostService.save(post);
        return Result.success("岗位添加成功");
    }

    // 修改岗位
    @PutMapping("/post")
    public Result<String> updatePost(@RequestBody ExamPost post) {
        examPostService.updateById(post);
        return Result.success("岗位更新成功");
    }

    // 删除岗位
    @DeleteMapping("/post/{id}")
    public Result<String> deletePost(@PathVariable Long id) {
        examPostService.removeById(id);
        return Result.success("岗位已删除");
    }

    /**
     * 获取岗位匹配详情
     * 用于前端展示各项匹配度分析
     */
    @GetMapping("/match-detail/{postId}")
    public Result<MatchScoreCalculator.MatchDetail> getMatchDetail(
            @RequestParam Long userId,
            @PathVariable Long postId) {
        try {
            // 这里需要获取UserProfile，可以通过Feign调用
            // 暂时返回空对象，实际使用时需要完善
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(500, "获取匹配详情失败: " + e.getMessage());
        }
    }
}
