// 管理员考试控制器：提供岗位管理、上岸率数据维护等管理员功能
package com.graduation.exam.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.common.Result;
import com.graduation.exam.entity.ExamPassRate;
import com.graduation.exam.entity.ExamPost;
import com.graduation.exam.service.ExamPassRateService;
import com.graduation.exam.service.ExamPostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 管理员 - 岗位管理接口
 */
@RestController
@RequestMapping("/admin/exam")
public class AdminExamController {

    @Autowired
    private ExamPostService examPostService;

    @Autowired
    private ExamPassRateService examPassRateService;

    /**
     * 分页查询岗位列表
     */
    @GetMapping("/post/list")
    public Result<Page<ExamPost>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String examType,
            @RequestParam(required = false) String area
    ) {
        Page<ExamPost> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ExamPost> wrapper = new LambdaQueryWrapper<>();
        
        if (examType != null && !examType.isEmpty()) {
            wrapper.eq(ExamPost::getExamType, examType);
        }
        if (area != null && !area.isEmpty()) {
            wrapper.eq(ExamPost::getArea, area);
        }
        
        wrapper.orderByDesc(ExamPost::getCreateTime);
        return Result.success(examPostService.page(page, wrapper));
    }

    /**
     * 获取岗位详情
     */
    @GetMapping("/post/{id}")
    public Result<ExamPost> getById(@PathVariable Long id) {
        ExamPost post = examPostService.getById(id);
        if (post == null) {
            return Result.error(404, "岗位不存在");
        }
        return Result.success(post);
    }

    /**
     * 添加岗位
     */
    @PostMapping("/post")
    public Result<String> addPost(@RequestBody ExamPost post) {
        post.setCreateTime(new Date());
        post.setUpdateTime(new Date());
        examPostService.save(post);
        return Result.success("添加成功");
    }

    /**
     * 更新岗位信息
     */
    @PutMapping("/post")
    public Result<String> updatePost(@RequestBody ExamPost post) {
        if (post.getId() == null) {
            return Result.error(400, "岗位ID不能为空");
        }
        
        ExamPost exist = examPostService.getById(post.getId());
        if (exist == null) {
            return Result.error(404, "岗位不存在");
        }
        
        post.setUpdateTime(new Date());
        examPostService.updateById(post);
        return Result.success("更新成功");
    }

    /**
     * 删除岗位
     */
    @DeleteMapping("/post/{id}")
    public Result<String> deletePost(@PathVariable Long id) {
        ExamPost post = examPostService.getById(id);
        if (post == null) {
            return Result.error(404, "岗位不存在");
        }
        examPostService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 批量删除岗位
     */
    @DeleteMapping("/post/batch")
    public Result<String> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error(400, "请选择要删除的岗位");
        }
        examPostService.removeByIds(ids);
        return Result.success("批量删除成功");
    }

    /**
     * 查询岗位上岸率数据
     */
    @GetMapping("/pass-rate/{postId}")
    public Result<List<ExamPassRate>> getPassRate(@PathVariable Long postId) {
        List<ExamPassRate> list = examPassRateService.lambdaQuery()
                .eq(ExamPassRate::getPostId, postId)
                .orderByAsc(ExamPassRate::getExamYear)
                .list();
        return Result.success(list);
    }

    /**
     * 添加或更新岗位上岸率数据
     */
    @PostMapping("/pass-rate")
    public Result<String> savePassRate(@RequestBody ExamPassRate passRate) {
        if (passRate.getPostId() == null || passRate.getExamYear() == null) {
            return Result.error(400, "岗位ID和考试年份不能为空");
        }
        
        // 检查是否已存在该年份数据
        ExamPassRate exist = examPassRateService.lambdaQuery()
                .eq(ExamPassRate::getPostId, passRate.getPostId())
                .eq(ExamPassRate::getExamYear, passRate.getExamYear())
                .one();
        
        if (exist != null) {
            // 更新已有数据
            passRate.setId(exist.getId());
            examPassRateService.updateById(passRate);
            return Result.success("更新成功");
        } else {
            // 新增数据
            examPassRateService.save(passRate);
            return Result.success("添加成功");
        }
    }

    /**
     * 删除上岸率数据
     */
    @DeleteMapping("/pass-rate/{id}")
    public Result<String> deletePassRate(@PathVariable Long id) {
        examPassRateService.removeById(id);
        return Result.success("删除成功");
    }
}
