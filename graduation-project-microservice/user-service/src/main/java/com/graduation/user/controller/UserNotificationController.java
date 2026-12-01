// 用户通知控制器：管理用户通知、公告订阅和消息推送
package com.graduation.user.controller;

import com.graduation.common.Result;
import com.graduation.user.entity.NoticeSubscription;
import com.graduation.user.entity.UserNotification;
import com.graduation.user.service.NoticeSubscriptionService;
import com.graduation.user.service.UserNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员发送通知请求DTO
 */
class AdminSendNotificationRequest {
    private Long userId;
    private String title;
    private String content;
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}

/**
 * 用户通知管理接口
 */
@RestController
@RequestMapping("/user/notification")
public class UserNotificationController {

    @Autowired
    private UserNotificationService userNotificationService;

    @Autowired
    private NoticeSubscriptionService subscriptionService;

    /**
     * 获取用户通知列表
     */
    @GetMapping("/list/{userId}")
    public Result<List<UserNotification>> getNotifications(@PathVariable Long userId) {
        List<UserNotification> list = userNotificationService.lambdaQuery()
                .eq(UserNotification::getUserId, userId)
                .orderByDesc(UserNotification::getCreateTime)
                .list();
        return Result.success(list);
    }

    /**
     * 获取未读通知数量
     */
    @GetMapping("/unread-count/{userId}")
    public Result<Long> getUnreadCount(@PathVariable Long userId) {
        long count = userNotificationService.lambdaQuery()
                .eq(UserNotification::getUserId, userId)
                .eq(UserNotification::getIsRead, 0)
                .count();
        return Result.success(count);
    }

    /**
     * 标记通知为已读
     */
    @PutMapping("/read/{id}")
    public Result<String> markAsRead(@PathVariable Long id) {
        UserNotification notification = userNotificationService.getById(id);
        if (notification == null) {
            return Result.error(404, "通知不存在");
        }

        notification.setIsRead(1);
        userNotificationService.updateById(notification);
        return Result.success("标记成功");
    }

    /**
     * 全部标记为已读
     */
    @PutMapping("/read-all/{userId}")
    public Result<String> markAllAsRead(@PathVariable Long userId) {
        List<UserNotification> notifications = userNotificationService.lambdaQuery()
                .eq(UserNotification::getUserId, userId)
                .eq(UserNotification::getIsRead, 0)
                .list();

        for (UserNotification notification : notifications) {
            notification.setIsRead(1);
        }
        userNotificationService.updateBatchById(notifications);
        return Result.success("全部标记成功");
    }

    /**
     * 删除通知
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteNotification(@PathVariable Long id) {
        userNotificationService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 管理员发送通知给单个用户
     */
    @PostMapping("/admin/send")
    public Result<String> adminSendNotification(@RequestBody AdminSendNotificationRequest request) {
        if (request.getUserId() == null || request.getTitle() == null || request.getTitle().isEmpty()) {
            return Result.error(400, "参数不能为空");
        }
        
        UserNotification notification = new UserNotification();
        notification.setUserId(request.getUserId());
        notification.setNoticeTitle(request.getTitle());
        notification.setNoticeType("admin");
        notification.setContent(request.getContent());
        notification.setIsRead(0);
        notification.setCreateTime(new Date());
        
        userNotificationService.save(notification);
        return Result.success("通知发送成功");
    }

    /**
     * 管理员批量发送通知给多个用户
     */
    @PostMapping("/admin/batch-send")
    public Result<Map<String, Object>> adminBatchSendNotification(
            @RequestParam List<Long> userIds,
            @RequestParam String title,
            @RequestParam(required = false) String content) {
        
        if (userIds == null || userIds.isEmpty()) {
            return Result.error(400, "用户ID列表不能为空");
        }
        if (title == null || title.isEmpty()) {
            return Result.error(400, "通知标题不能为空");
        }
        
        int successCount = 0;
        for (Long userId : userIds) {
            try {
                UserNotification notification = new UserNotification();
                notification.setUserId(userId);
                notification.setNoticeTitle(title);
                notification.setNoticeType("admin");
                notification.setContent(content);
                notification.setIsRead(0);
                notification.setCreateTime(new Date());
                
                userNotificationService.save(notification);
                successCount++;
            } catch (Exception e) {
                continue;
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("totalCount", userIds.size());
        
        return Result.success(result);
    }

    /**
     * 推送公告给订阅用户（供exam-service调用）
     */
    @PostMapping("/push")
    public Result<Map<String, Object>> pushNoticeToSubscribers(
            @RequestParam Long noticeId,
            @RequestParam String noticeTitle,
            @RequestParam String noticeType) {
        
        // 查询订阅了该类型公告的用户
        List<NoticeSubscription> subscriptions = subscriptionService.lambdaQuery()
                .and(wrapper -> wrapper
                        .eq(NoticeSubscription::getSubscriptionType, noticeType)
                        .or()
                        .eq(NoticeSubscription::getSubscriptionType, "all"))
                .list();

        // 为订阅用户创建通知
        int pushCount = 0;
        for (NoticeSubscription subscription : subscriptions) {
            // 检查是否已经推送过
            long existCount = userNotificationService.lambdaQuery()
                    .eq(UserNotification::getUserId, subscription.getUserId())
                    .eq(UserNotification::getNoticeId, noticeId)
                    .count();

            if (existCount == 0) {
                UserNotification notification = new UserNotification();
                notification.setUserId(subscription.getUserId());
                notification.setNoticeId(noticeId);
                notification.setNoticeTitle(noticeTitle);
                notification.setNoticeType(noticeType);
                notification.setIsRead(0);
                notification.setCreateTime(new Date());
                
                userNotificationService.save(notification);
                pushCount++;
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("pushCount", pushCount);
        result.put("totalSubscribers", subscriptions.size());
        
        return Result.success(result);
    }
}