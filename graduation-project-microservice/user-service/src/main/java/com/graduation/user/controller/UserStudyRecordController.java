// 用户学习记录控制器：跟踪用户学习进度、时长和完成状态
package com.graduation.user.controller;

import com.graduation.common.Result;
import com.graduation.user.entity.UserStudyRecord;
import com.graduation.user.service.UserStudyRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户学习记录管理接口
 */
@RestController
@RequestMapping("/user/study-record")
public class UserStudyRecordController {

    @Autowired
    private UserStudyRecordService userStudyRecordService;

    /**
     * 添加或更新学习记录
     */
    @PostMapping("/save")
    public Result<String> saveStudyRecord(@RequestBody UserStudyRecord record) {
        if (record.getUserId() == null || record.getResourceId() == null) {
            return Result.error(400, "参数错误");
        }

        // 检查是否已存在该资源的学习记录
        UserStudyRecord exist = userStudyRecordService.lambdaQuery()
                .eq(UserStudyRecord::getUserId, record.getUserId())
                .eq(UserStudyRecord::getResourceId, record.getResourceId())
                .one();

        if (exist != null) {
            // 更新现有记录
            exist.setStudyDuration(record.getStudyDuration());
            exist.setStudyProgress(record.getStudyProgress());
            exist.setStudyStatus(record.getStudyStatus());
            exist.setUpdateTime(new Date());
            userStudyRecordService.updateById(exist);
        } else {
            // 新增记录
            record.setStudyStatus("learning");
            record.setCreateTime(new Date());
            record.setUpdateTime(new Date());
            userStudyRecordService.save(record);
        }

        return Result.success("保存成功");
    }

    /**
     * 获取用户学习记录列表
     */
    @GetMapping("/list/{userId}")
    public Result<List<UserStudyRecord>> getStudyRecords(@PathVariable Long userId) {
        List<UserStudyRecord> list = userStudyRecordService.lambdaQuery()
                .eq(UserStudyRecord::getUserId, userId)
                .orderByDesc(UserStudyRecord::getUpdateTime)
                .list();
        return Result.success(list);
    }

    /**
     * 获取学习统计
     */
    @GetMapping("/statistics/{userId}")
    public Result<Map<String, Object>> getStudyStatistics(@PathVariable Long userId) {
        Map<String, Object> statistics = new HashMap<>();

        // 总学习资源数
        long totalResources = userStudyRecordService.lambdaQuery()
                .eq(UserStudyRecord::getUserId, userId)
                .count();
        statistics.put("totalResources", totalResources);

        // 已完成资源数
        long completedResources = userStudyRecordService.lambdaQuery()
                .eq(UserStudyRecord::getUserId, userId)
                .eq(UserStudyRecord::getStudyStatus, "completed")
                .count();
        statistics.put("completedResources", completedResources);

        // 学习中资源数
        long learningResources = userStudyRecordService.lambdaQuery()
                .eq(UserStudyRecord::getUserId, userId)
                .eq(UserStudyRecord::getStudyStatus, "learning")
                .count();
        statistics.put("learningResources", learningResources);

        // 总学习时长（分钟）
        List<UserStudyRecord> records = userStudyRecordService.lambdaQuery()
                .eq(UserStudyRecord::getUserId, userId)
                .list();
        int totalDuration = records.stream()
                .mapToInt(r -> r.getStudyDuration() == null ? 0 : r.getStudyDuration())
                .sum();
        statistics.put("totalDuration", totalDuration);

        return Result.success(statistics);
    }

    /**
     * 删除学习记录
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteStudyRecord(@PathVariable Long id) {
        userStudyRecordService.removeById(id);
        return Result.success("删除成功");
    }
}
