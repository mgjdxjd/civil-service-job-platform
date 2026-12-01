// 用户反馈控制器：处理用户反馈提交、管理员回复和状态管理
package com.graduation.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.common.Result;
import com.graduation.user.entity.UserFeedback;
import com.graduation.user.service.UserFeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 用户反馈管理接口
 */
@RestController
@RequestMapping("/user/feedback")
public class UserFeedbackController {

    @Autowired
    private UserFeedbackService userFeedbackService;

    /**
     * 提交反馈
     */
    @PostMapping("/submit")
    public Result<String> submitFeedback(@RequestBody UserFeedback feedback) {
        if (feedback.getUserId() == null || feedback.getTitle() == null || feedback.getContent() == null) {
            return Result.error(400, "参数错误");
        }

        feedback.setStatus("pending");
        feedback.setCreateTime(new Date());
        feedback.setUpdateTime(new Date());
        userFeedbackService.save(feedback);
        return Result.success("提交成功，我们会尽快处理");
    }

    /**
     * 获取用户反馈列表
     */
    @GetMapping("/list/{userId}")
    public Result<List<UserFeedback>> getUserFeedbacks(@PathVariable Long userId) {
        List<UserFeedback> list = userFeedbackService.lambdaQuery()
                .eq(UserFeedback::getUserId, userId)
                .orderByDesc(UserFeedback::getCreateTime)
                .list();
        return Result.success(list);
    }

    /**
     * 管理员查询所有反馈（分页）
     */
    @GetMapping("/admin/list")
    public Result<Page<UserFeedback>> adminList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String feedbackType
    ) {
        Page<UserFeedback> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UserFeedback> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.isEmpty()) {
            wrapper.eq(UserFeedback::getStatus, status);
        }
        if (feedbackType != null && !feedbackType.isEmpty()) {
            wrapper.eq(UserFeedback::getFeedbackType, feedbackType);
        }

        wrapper.orderByDesc(UserFeedback::getCreateTime);
        return Result.success(userFeedbackService.page(page, wrapper));
    }

    /**
     * 管理员回复反馈
     */
    @PostMapping("/admin/reply")
    public Result<String> replyFeedback(
            @RequestParam Long id,
            @RequestParam String reply) {
        
        UserFeedback feedback = userFeedbackService.getById(id);
        if (feedback == null) {
            return Result.error(404, "反馈不存在");
        }

        feedback.setAdminReply(reply);
        feedback.setStatus("resolved");
        feedback.setUpdateTime(new Date());
        userFeedbackService.updateById(feedback);
        return Result.success("回复成功");
    }

    /**
     * 管理员更新反馈状态
     */
    @PutMapping("/admin/status/{id}")
    public Result<String> updateFeedbackStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        
        UserFeedback feedback = userFeedbackService.getById(id);
        if (feedback == null) {
            return Result.error(404, "反馈不存在");
        }

        feedback.setStatus(status);
        feedback.setUpdateTime(new Date());
        userFeedbackService.updateById(feedback);
        return Result.success("更新成功");
    }

    /**
     * 删除反馈
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteFeedback(@PathVariable Long id) {
        userFeedbackService.removeById(id);
        return Result.success("删除成功");
    }
}
