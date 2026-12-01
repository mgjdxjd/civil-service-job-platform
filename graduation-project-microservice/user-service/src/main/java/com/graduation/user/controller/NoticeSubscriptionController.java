// 公告订阅控制器：管理用户对不同类型公告的订阅和取消订阅
package com.graduation.user.controller;

import com.graduation.common.Result;
import com.graduation.user.entity.NoticeSubscription;
import com.graduation.user.service.NoticeSubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 公告订阅管理接口
 */
@RestController
@RequestMapping("/user/subscription")
public class NoticeSubscriptionController {

    @Autowired
    private NoticeSubscriptionService subscriptionService;

    /**
     * 订阅公告类型
     */
    @PostMapping("/subscribe")
    public Result<String> subscribe(@RequestBody NoticeSubscription subscription) {
        if (subscription.getUserId() == null || subscription.getSubscriptionType() == null) {
            return Result.error(400, "参数错误");
        }

        // 检查是否已订阅
        NoticeSubscription exist = subscriptionService.lambdaQuery()
                .eq(NoticeSubscription::getUserId, subscription.getUserId())
                .eq(NoticeSubscription::getSubscriptionType, subscription.getSubscriptionType())
                .one();

        if (exist != null) {
            return Result.error(400, "已订阅该类型公告");
        }

        // 如果订阅的是"all"，则删除其他具体类型的订阅
        if ("all".equals(subscription.getSubscriptionType())) {
            subscriptionService.lambdaUpdate()
                    .eq(NoticeSubscription::getUserId, subscription.getUserId())
                    .ne(NoticeSubscription::getSubscriptionType, "all")
                    .remove();
        }

        subscription.setCreateTime(new Date());
        subscriptionService.save(subscription);
        return Result.success("订阅成功");
    }

    /**
     * 取消订阅
     */
    @DeleteMapping("/unsubscribe/{userId}/{type}")
    public Result<String> unsubscribe(@PathVariable Long userId, @PathVariable String type) {
        subscriptionService.lambdaUpdate()
                .eq(NoticeSubscription::getUserId, userId)
                .eq(NoticeSubscription::getSubscriptionType, type)
                .remove();
        return Result.success("取消订阅成功");
    }

    /**
     * 获取用户订阅列表
     */
    @GetMapping("/list/{userId}")
    public Result<List<NoticeSubscription>> getSubscriptions(@PathVariable Long userId) {
        List<NoticeSubscription> list = subscriptionService.lambdaQuery()
                .eq(NoticeSubscription::getUserId, userId)
                .list();
        return Result.success(list);
    }

    /**
     * 检查用户是否已订阅某类型
     */
    @GetMapping("/check/{userId}/{type}")
    public Result<Boolean> checkSubscription(@PathVariable Long userId, @PathVariable String type) {
        // 检查是否订阅了该类型或"all"
        long count = subscriptionService.lambdaQuery()
                .eq(NoticeSubscription::getUserId, userId)
                .and(wrapper -> wrapper
                        .eq(NoticeSubscription::getSubscriptionType, type)
                        .or()
                        .eq(NoticeSubscription::getSubscriptionType, "all"))
                .count();
        return Result.success(count > 0);
    }
}
