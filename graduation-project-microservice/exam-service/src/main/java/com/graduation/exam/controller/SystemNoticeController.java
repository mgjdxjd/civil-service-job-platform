// 系统公告控制器：处理公告发布、推送和管理员公告操作
package com.graduation.exam.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.common.Result;
import com.graduation.exam.entity.SystemNotice;
import com.graduation.exam.feign.UserNoticeFeignService;
import com.graduation.exam.service.SystemNoticeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 系统公告管理接口
 */
@Slf4j
@RestController
@RequestMapping("/exam/notice")
public class SystemNoticeController {

    @Autowired
    private SystemNoticeService systemNoticeService;

    @Autowired
    private UserNoticeFeignService userNoticeFeignService;

    /**
     * 查询已发布的公告列表（用户端）
     */
    @GetMapping("/list")
    public Result<List<SystemNotice>> getNotices(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "10") Integer limit
    ) {
        LambdaQueryWrapper<SystemNotice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemNotice::getStatus, "published");

        if (type != null && !type.isEmpty()) {
            wrapper.eq(SystemNotice::getType, type);
        }

        wrapper.orderByDesc(SystemNotice::getIsTop)
                .orderByDesc(SystemNotice::getPublishTime)
                .last("LIMIT " + limit);

        List<SystemNotice> list = systemNoticeService.list(wrapper);
        return Result.success(list);
    }

    /**
     * 查询公告详情
     */
    @GetMapping("/{id}")
    public Result<SystemNotice> getNoticeDetail(@PathVariable Long id) {
        SystemNotice notice = systemNoticeService.getById(id);
        if (notice == null) {
            return Result.error(404, "公告不存在");
        }
        return Result.success(notice);
    }

    /**
     * 管理员查询所有公告（分页）
     */
    @GetMapping("/admin/list")
    public Result<Page<SystemNotice>> adminList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status
    ) {
        Page<SystemNotice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SystemNotice> wrapper = new LambdaQueryWrapper<>();

        if (type != null && !type.isEmpty()) {
            wrapper.eq(SystemNotice::getType, type);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(SystemNotice::getStatus, status);
        }

        wrapper.orderByDesc(SystemNotice::getIsTop)
                .orderByDesc(SystemNotice::getCreateTime);

        return Result.success(systemNoticeService.page(page, wrapper));
    }

    /**
     * 管理员发布公告
     */
    @PostMapping("/admin/publish")
    public Result<String> publishNotice(@RequestBody SystemNotice notice) {
        if (notice.getTitle() == null || notice.getContent() == null) {
            return Result.error(400, "标题和内容不能为空");
        }

        // 保存公告
        notice.setStatus("published");
        notice.setPublishTime(new Date());
        notice.setCreateTime(new Date());
        notice.setUpdateTime(new Date());
        systemNoticeService.save(notice);

        // 异步推送给订阅用户
        try {
            String noticeType = notice.getType() != null ? notice.getType() : "system";
            userNoticeFeignService.pushNoticeToSubscribers(
                    notice.getId(),
                    notice.getTitle(),
                    noticeType
            );
            log.info("公告[{}]发布成功，已触发推送", notice.getTitle());
        } catch (Exception e) {
            log.error("公告推送失败: {}", e.getMessage());
            // 推送失败不影响公告发布
        }

        return Result.success("发布成功");
    }

    /**
     * 管理员保存草稿
     */
    @PostMapping("/admin/draft")
    public Result<String> saveDraft(@RequestBody SystemNotice notice) {
        if (notice.getTitle() == null || notice.getContent() == null) {
            return Result.error(400, "标题和内容不能为空");
        }

        notice.setStatus("draft");
        notice.setCreateTime(new Date());
        notice.setUpdateTime(new Date());
        systemNoticeService.save(notice);
        return Result.success("草稿保存成功");
    }

    /**
     * 管理员更新公告
     */
    @PutMapping("/admin/update")
    public Result<String> updateNotice(@RequestBody SystemNotice notice) {
        if (notice.getId() == null) {
            return Result.error(400, "公告ID不能为空");
        }

        SystemNotice exist = systemNoticeService.getById(notice.getId());
        if (exist == null) {
            return Result.error(404, "公告不存在");
        }

        notice.setUpdateTime(new Date());
        systemNoticeService.updateById(notice);
        return Result.success("更新成功");
    }

    /**
     * 管理员删除公告
     */
    @DeleteMapping("/admin/delete/{id}")
    public Result<String> deleteNotice(@PathVariable Long id) {
        systemNoticeService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 管理员置顶/取消置顶
     */
    @PutMapping("/admin/top/{id}")
    public Result<String> toggleTop(@PathVariable Long id, @RequestParam Integer isTop) {
        SystemNotice notice = systemNoticeService.getById(id);
        if (notice == null) {
            return Result.error(404, "公告不存在");
        }

        notice.setIsTop(isTop);
        notice.setUpdateTime(new Date());
        systemNoticeService.updateById(notice);
        return Result.success("操作成功");
    }

    /**
     * 管理员归档公告
     */
    @PutMapping("/admin/archive/{id}")
    public Result<String> archiveNotice(@PathVariable Long id) {
        SystemNotice notice = systemNoticeService.getById(id);
        if (notice == null) {
            return Result.error(404, "公告不存在");
        }

        notice.setStatus("archived");
        notice.setUpdateTime(new Date());
        systemNoticeService.updateById(notice);
        return Result.success("归档成功");
    }
}
