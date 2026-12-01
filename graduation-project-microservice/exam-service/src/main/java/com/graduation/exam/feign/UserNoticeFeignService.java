// 用户通知Feign接口：提供跨服务推送公告通知到user-service的功能
package com.graduation.exam.feign;

import com.graduation.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 用户服务Feign接口（通知推送相关）
 */
@FeignClient(value = "user-service", contextId = "userNoticeFeignService")
public interface UserNoticeFeignService {

    /**
     * 推送公告给订阅用户
     * @param noticeId 公告ID
     * @param noticeTitle 公告标题
     * @param noticeType 公告类型
     * @return 推送结果
     */
    @PostMapping("/user/notification/push")
    Result<Map<String, Object>> pushNoticeToSubscribers(
            @RequestParam Long noticeId,
            @RequestParam String noticeTitle,
            @RequestParam String noticeType
    );
}
