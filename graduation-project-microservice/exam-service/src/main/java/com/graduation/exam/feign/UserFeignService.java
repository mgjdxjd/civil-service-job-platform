// 用户服务Feign接口：提供跨服务调用user-service获取用户信息和收藏数据
package com.graduation.exam.feign;

import com.graduation.common.Result;
import com.graduation.exam.entity.SysUser;
import com.graduation.exam.entity.UserProfile;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(value = "user-service")
public interface UserFeignService {
    @GetMapping("/user/{userId}")
    Result<SysUser> getUserInfo(@PathVariable Long userId);

    // 新增：获取用户个人资料
    @GetMapping("/user/profile/{userId}")
    Result<UserProfile> getUserProfile(@PathVariable Long userId);

    // 获取岗位收藏数
    @GetMapping("/user/favorite/count/{postId}")
    Result<Long> getPostFavoriteCount(@PathVariable Long postId);

    // 获取用户总数
    @GetMapping("/user/count")
    Result<Long> getUserCount();
}


