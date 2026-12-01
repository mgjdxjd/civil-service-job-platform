package com.graduation.exam.service;

import com.graduation.exam.entity.ExamPost;
import com.graduation.exam.feign.UserFeignService;
import com.graduation.exam.service.ExamPostService;
import com.graduation.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 热门岗位同步服务
 */
@Slf4j
@Service
public class HotPostSyncService {

    @Autowired
    private ExamPostService examPostService;

    @Autowired
    private UserFeignService userFeignService;

    /**
     * 定时同步岗位收藏数
     * 每10分钟执行一次
     */
    @Scheduled(cron = "0 */10 * * * ?")
    public void syncFavoriteCount() {
        log.info("开始同步岗位收藏数...");
        
        List<ExamPost> posts = examPostService.list();
        int successCount = 0;
        int failCount = 0;

        for (ExamPost post : posts) {
            try {
                Result<Long> countResult = userFeignService.getPostFavoriteCount(post.getId());
                if (countResult.getCode() == 200 && countResult.getData() != null) {
                    post.setFavoriteCount(countResult.getData().intValue());
                    examPostService.updateById(post);
                    successCount++;
                } else {
                    failCount++;
                }
            } catch (Exception e) {
                log.error("同步岗位{}收藏数失败: {}", post.getId(), e.getMessage());
                failCount++;
            }
        }

        log.info("岗位收藏数同步完成，成功: {}，失败: {}", successCount, failCount);
    }

    /**
     * 手动触发同步
     */
    public void manualSync() {
        log.info("手动触发岗位收藏数同步...");
        syncFavoriteCount();
    }
}
