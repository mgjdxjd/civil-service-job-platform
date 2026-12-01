// 系统管理控制器：提供系统配置、操作日志、登录日志等系统级管理功能
package com.graduation.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.common.Result;
import com.graduation.user.entity.OperationLog;
import com.graduation.user.entity.LoginLog;
import com.graduation.user.entity.SystemConfig;
import com.graduation.user.service.OperationLogService;
import com.graduation.user.service.LoginLogService;
import com.graduation.user.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 系统管理和日志接口
 */
@RestController
@RequestMapping("/admin/system")
public class SystemManagementController {

    @Autowired
    private SystemConfigService systemConfigService;

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private LoginLogService loginLogService;

    // ==================== 系统配置管理 ====================

    /**
     * 获取系统配置列表
     */
    @GetMapping("/config/list")
    public Result<List<SystemConfig>> getConfigList() {
        List<SystemConfig> list = systemConfigService.list();
        return Result.success(list);
    }

    /**
     * 根据key获取配置值
     */
    @GetMapping("/config/{key}")
    public Result<String> getConfigValue(@PathVariable String key) {
        SystemConfig config = systemConfigService.lambdaQuery()
                .eq(SystemConfig::getConfigKey, key)
                .one();
        return config != null ? Result.success(config.getConfigValue()) : Result.error(404, "配置不存在");
    }

    /**
     * 更新系统配置
     */
    @PutMapping("/config")
    public Result<String> updateConfig(@RequestBody SystemConfig config) {
        if (config.getConfigKey() == null) {
            return Result.error(400, "配置键不能为空");
        }

        SystemConfig exist = systemConfigService.lambdaQuery()
                .eq(SystemConfig::getConfigKey, config.getConfigKey())
                .one();

        if (exist != null) {
            config.setId(exist.getId());
            config.setUpdateTime(new Date());
            systemConfigService.updateById(config);
        } else {
            config.setCreateTime(new Date());
            config.setUpdateTime(new Date());
            systemConfigService.save(config);
        }

        return Result.success("配置更新成功");
    }

    /**
     * 批量更新配置
     */
    @PutMapping("/config/batch")
    public Result<String> batchUpdateConfig(@RequestBody List<SystemConfig> configs) {
        for (SystemConfig config : configs) {
            config.setUpdateTime(new Date());
        }
        systemConfigService.updateBatchById(configs);
        return Result.success("批量更新成功");
    }

    // ==================== 操作日志管理 ====================

    /**
     * 查询操作日志（分页）
     */
    @GetMapping("/operation-log/list")
    public Result<Page<OperationLog>> getOperationLogList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String module
    ) {
        Page<OperationLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();

        if (userId != null) {
            wrapper.eq(OperationLog::getUserId, userId);
        }
        if (operationType != null && !operationType.isEmpty()) {
            wrapper.eq(OperationLog::getOperationType, operationType);
        }
        if (module != null && !module.isEmpty()) {
            wrapper.eq(OperationLog::getModule, module);
        }

        wrapper.orderByDesc(OperationLog::getCreateTime);
        return Result.success(operationLogService.page(page, wrapper));
    }

    /**
     * 删除操作日志
     */
    @DeleteMapping("/operation-log/delete/{id}")
    public Result<String> deleteOperationLog(@PathVariable Long id) {
        operationLogService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 清空操作日志
     */
    @DeleteMapping("/operation-log/clear")
    public Result<String> clearOperationLog() {
        operationLogService.remove(null);
        return Result.success("清空成功");
    }

    // ==================== 登录日志管理 ====================

    /**
     * 查询登录日志（分页）
     */
    @GetMapping("/login-log/list")
    public Result<Page<LoginLog>> getLoginLogList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status
    ) {
        Page<LoginLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<LoginLog> wrapper = new LambdaQueryWrapper<>();

        if (userId != null) {
            wrapper.eq(LoginLog::getUserId, userId);
        }
        if (status != null) {
            wrapper.eq(LoginLog::getStatus, status);
        }

        wrapper.orderByDesc(LoginLog::getCreateTime);
        return Result.success(loginLogService.page(page, wrapper));
    }

    /**
     * 删除登录日志
     */
    @DeleteMapping("/login-log/delete/{id}")
    public Result<String> deleteLoginLog(@PathVariable Long id) {
        loginLogService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 清空登录日志
     */
    @DeleteMapping("/login-log/clear")
    public Result<String> clearLoginLog() {
        loginLogService.remove(null);
        return Result.success("清空成功");
    }

    // ==================== 系统信息 ====================

    /**
     * 获取系统基本信息
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> getSystemInfo() {
        Map<String, Object> info = new java.util.HashMap<>();
        info.put("systemName", "公务员考试报考指导系统");
        info.put("version", "1.0.0");
        info.put("totalUsers", 0); // 可通过Feign调用user-service获取
        info.put("totalPosts", 0); // 可通过Feign调用exam-service获取
        return Result.success(info);
    }
}
