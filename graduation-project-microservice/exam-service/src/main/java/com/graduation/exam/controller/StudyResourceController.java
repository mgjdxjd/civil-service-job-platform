// 学习资源控制器：管理学习资源的上传、查询、下载和状态管理
package com.graduation.exam.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.common.Result;
import com.graduation.exam.entity.StudyResource;
import com.graduation.exam.service.StudyResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 学习资源管理接口
 */
@RestController
@RequestMapping("/exam/resource")
public class StudyResourceController {

    @Autowired
    private StudyResourceService studyResourceService;

    /**
     * 查询已发布的学习资源列表（用户端）
     */
    @GetMapping("/list")
    public Result<List<StudyResource>> getResources(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String examType,
            @RequestParam(required = false) String subject
    ) {
        LambdaQueryWrapper<StudyResource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyResource::getStatus, "published");

        if (type != null && !type.isEmpty()) {
            wrapper.eq(StudyResource::getType, type);
        }
        if (examType != null && !examType.isEmpty()) {
            wrapper.eq(StudyResource::getExamType, examType);
        }
        if (subject != null && !subject.isEmpty()) {
            wrapper.eq(StudyResource::getSubject, subject);
        }

        wrapper.orderByDesc(StudyResource::getCreateTime);

        List<StudyResource> list = studyResourceService.list(wrapper);
        return Result.success(list);
    }

    /**
     * 分页查询学习资源（用户端）
     */
    @GetMapping("/page")
    public Result<Page<StudyResource>> getPageResources(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String examType,
            @RequestParam(required = false) String subject
    ) {
        Page<StudyResource> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<StudyResource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyResource::getStatus, "published");

        if (type != null && !type.isEmpty()) {
            wrapper.eq(StudyResource::getType, type);
        }
        if (examType != null && !examType.isEmpty()) {
            wrapper.eq(StudyResource::getExamType, examType);
        }
        if (subject != null && !subject.isEmpty()) {
            wrapper.eq(StudyResource::getSubject, subject);
        }

        wrapper.orderByDesc(StudyResource::getCreateTime);

        return Result.success(studyResourceService.page(page, wrapper));
    }

    /**
     * 查询资源详情
     */
    @GetMapping("/{id}")
    public Result<StudyResource> getResourceDetail(@PathVariable Long id) {
        StudyResource resource = studyResourceService.getById(id);
        if (resource == null) {
            return Result.error(404, "资源不存在");
        }

        // 增加浏览量
        if (resource.getViewCount() == null) {
            resource.setViewCount(0);
        }
        resource.setViewCount(resource.getViewCount() + 1);
        studyResourceService.updateById(resource);

        return Result.success(resource);
    }

    /**
     * 管理员查询所有资源（分页）
     */
    @GetMapping("/admin/list")
    public Result<Page<StudyResource>> adminList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type
    ) {
        Page<StudyResource> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<StudyResource> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.isEmpty()) {
            wrapper.eq(StudyResource::getStatus, status);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(StudyResource::getType, type);
        }

        wrapper.orderByDesc(StudyResource::getCreateTime);

        return Result.success(studyResourceService.page(page, wrapper));
    }

    /**
     * 管理员上传资源
     */
    @PostMapping("/admin/upload")
    public Result<String> uploadResource(@RequestBody StudyResource resource) {
        if (resource.getTitle() == null || resource.getFilePath() == null) {
            return Result.error(400, "标题和文件路径不能为空");
        }

        resource.setStatus("published");
        resource.setDownloadCount(0);
        resource.setViewCount(0);
        resource.setCreateTime(new Date());
        resource.setUpdateTime(new Date());
        studyResourceService.save(resource);
        return Result.success("上传成功");
    }

    /**
     * 管理员保存草稿
     */
    @PostMapping("/admin/draft")
    public Result<String> saveDraft(@RequestBody StudyResource resource) {
        if (resource.getTitle() == null) {
            return Result.error(400, "标题不能为空");
        }

        resource.setStatus("draft");
        resource.setCreateTime(new Date());
        resource.setUpdateTime(new Date());
        studyResourceService.save(resource);
        return Result.success("草稿保存成功");
    }

    /**
     * 管理员更新资源
     */
    @PutMapping("/admin/update")
    public Result<String> updateResource(@RequestBody StudyResource resource) {
        if (resource.getId() == null) {
            return Result.error(400, "资源ID不能为空");
        }

        StudyResource exist = studyResourceService.getById(resource.getId());
        if (exist == null) {
            return Result.error(404, "资源不存在");
        }

        resource.setUpdateTime(new Date());
        studyResourceService.updateById(resource);
        return Result.success("更新成功");
    }

    /**
     * 管理员删除资源
     */
    @DeleteMapping("/admin/delete/{id}")
    public Result<String> deleteResource(@PathVariable Long id) {
        studyResourceService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 管理员下架资源
     */
    @PutMapping("/admin/offline/{id}")
    public Result<String> offlineResource(@PathVariable Long id) {
        StudyResource resource = studyResourceService.getById(id);
        if (resource == null) {
            return Result.error(404, "资源不存在");
        }

        resource.setStatus("offline");
        resource.setUpdateTime(new Date());
        studyResourceService.updateById(resource);
        return Result.success("下架成功");
    }

    /**
     * 管理员上架资源
     */
    @PutMapping("/admin/online/{id}")
    public Result<String> onlineResource(@PathVariable Long id) {
        StudyResource resource = studyResourceService.getById(id);
        if (resource == null) {
            return Result.error(404, "资源不存在");
        }

        resource.setStatus("published");
        resource.setUpdateTime(new Date());
        studyResourceService.updateById(resource);
        return Result.success("上架成功");
    }

    /**
     * 增加下载次数
     */
    @PutMapping("/download/{id}")
    public Result<String> increaseDownload(@PathVariable Long id) {
        StudyResource resource = studyResourceService.getById(id);
        if (resource == null) {
            return Result.error(404, "资源不存在");
        }

        if (resource.getDownloadCount() == null) {
            resource.setDownloadCount(0);
        }
        resource.setDownloadCount(resource.getDownloadCount() + 1);
        resource.setUpdateTime(new Date());
        studyResourceService.updateById(resource);
        return Result.success("下载成功");
    }

    /**
     * 获取热门资源（按下载量排序）
     */
    @GetMapping("/hot")
    public Result<List<StudyResource>> getHotResources(
            @RequestParam(defaultValue = "10") Integer limit
    ) {
        LambdaQueryWrapper<StudyResource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyResource::getStatus, "published")
                .orderByDesc(StudyResource::getDownloadCount)
                .last("LIMIT " + limit);

        List<StudyResource> list = studyResourceService.list(wrapper);
        return Result.success(list);
    }

    /**
     * 获取最新资源
     */
    @GetMapping("/latest")
    public Result<List<StudyResource>> getLatestResources(
            @RequestParam(defaultValue = "10") Integer limit
    ) {
        LambdaQueryWrapper<StudyResource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyResource::getStatus, "published")
                .orderByDesc(StudyResource::getCreateTime)
                .last("LIMIT " + limit);

        List<StudyResource> list = studyResourceService.list(wrapper);
        return Result.success(list);
    }
}
