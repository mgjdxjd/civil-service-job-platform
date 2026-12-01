// 反馈控制器：处理用户留言提交和管理员回复管理
package com.graduation.exam.controller;

import com.graduation.common.Result;
import com.graduation.exam.entity.Feedback;
import com.graduation.exam.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/exam/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    // 用户提交留言
    @PostMapping
    public Result<String> submit(@RequestBody Feedback feedback) {
        feedback.setStatus("pending");
        feedbackService.save(feedback);
        return Result.success("留言已提交");
    }

    // 用户查看自己的留言
    @GetMapping("/my/{userId}")
    public Result<List<Feedback>> myFeedbacks(@PathVariable Long userId) {
        List<Feedback> list = feedbackService.lambdaQuery()
                .eq(Feedback::getUserId, userId)
                .orderByDesc(Feedback::getCreateTime)
                .list();
        return Result.success(list);
    }

    // 管理员查看所有留言（实际需网关角色保护，此处仅示例）
    @GetMapping("/all")
    public Result<List<Feedback>> all() {
        return Result.success(feedbackService.list());
    }

    // 管理员回复留言
    @PutMapping("/reply/{id}")
    public Result<String> reply(@PathVariable Long id, 
                               @RequestParam String reply,
                               @RequestParam(required = false) String status) {
        Feedback fb = feedbackService.getById(id);
        if (fb == null) return Result.error(404, "留言不存在");
        fb.setReply(reply);
        // 如果没有指定状态，使用默认的 "replied"；否则使用传入的状态
        fb.setStatus(status != null ? status : "replied");
        feedbackService.updateById(fb);
        return Result.success("回复成功");
    }

    // 管理员删除留言
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        Feedback fb = feedbackService.getById(id);
        if (fb == null) return Result.error(404, "留言不存在");
        feedbackService.removeById(id);
        return Result.success("删除成功");
    }
}