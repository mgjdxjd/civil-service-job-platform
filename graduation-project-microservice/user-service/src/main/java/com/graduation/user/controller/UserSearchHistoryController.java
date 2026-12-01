// 用户搜索历史控制器：管理用户的搜索记录和历史查询
package com.graduation.user.controller;

import com.graduation.common.Result;
import com.graduation.user.entity.UserSearchHistory;
import com.graduation.user.service.UserSearchHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 用户搜索历史管理接口
 */
@RestController
@RequestMapping("/user/search-history")
public class UserSearchHistoryController {

    @Autowired
    private UserSearchHistoryService userSearchHistoryService;

    /**
     * 添加搜索历史
     */
    @PostMapping("/save")
    public Result<String> saveSearchHistory(@RequestBody UserSearchHistory searchHistory) {
        if (searchHistory.getUserId() == null || searchHistory.getKeyword() == null) {
            return Result.error(400, "参数错误");
        }

        // 限制每个用户最多保存50条搜索历史
        long count = userSearchHistoryService.lambdaQuery()
                .eq(UserSearchHistory::getUserId, searchHistory.getUserId())
                .count();

        if (count >= 50) {
            // 删除最早的搜索历史
            List<UserSearchHistory> oldestList = userSearchHistoryService.lambdaQuery()
                    .eq(UserSearchHistory::getUserId, searchHistory.getUserId())
                    .orderByAsc(UserSearchHistory::getCreateTime)
                    .last("LIMIT 1")
                    .list();

            if (!oldestList.isEmpty()) {
                userSearchHistoryService.removeById(oldestList.get(0).getId());
            }
        }

        searchHistory.setCreateTime(new Date());
        userSearchHistoryService.save(searchHistory);
        return Result.success("保存成功");
    }

    /**
     * 获取用户搜索历史
     */
    @GetMapping("/list/{userId}")
    public Result<List<UserSearchHistory>> getSearchHistory(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "20") Integer limit) {
        
        List<UserSearchHistory> list = userSearchHistoryService.lambdaQuery()
                .eq(UserSearchHistory::getUserId, userId)
                .orderByDesc(UserSearchHistory::getCreateTime)
                .last("LIMIT " + limit)
                .list();
        
        return Result.success(list);
    }

    /**
     * 清空搜索历史
     */
    @DeleteMapping("/clear/{userId}")
    public Result<String> clearSearchHistory(@PathVariable Long userId) {
        userSearchHistoryService.lambdaUpdate()
                .eq(UserSearchHistory::getUserId, userId)
                .remove();
        return Result.success("清空成功");
    }

    /**
     * 删除单条搜索历史
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteSearchHistory(@PathVariable Long id) {
        userSearchHistoryService.removeById(id);
        return Result.success("删除成功");
    }
}
