// 系统配置控制器：管理系统配置的增删改查和批量获取
package com.graduation.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.common.Result;
import com.graduation.user.entity.SystemConfig;
import com.graduation.user.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统配置管理接口
 */
@RestController
@RequestMapping("/user/system-config")
public class SystemConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    /**
     * 获取系统配置列表
     */
    @GetMapping("/list")
    public Result<List<SystemConfig>> getConfigList() {
        List<SystemConfig> list = systemConfigService.lambdaQuery()
                .orderByDesc(SystemConfig::getCreateTime)
                .list();
        return Result.success(list);
    }

    /**
     * 分页查询系统配置
     */
    @GetMapping("/page")
    public Result<Page<SystemConfig>> getConfigPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String configType
    ) {
        Page<SystemConfig> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();

        if (configType != null && !configType.isEmpty()) {
            wrapper.eq(SystemConfig::getConfigType, configType);
        }

        wrapper.orderByDesc(SystemConfig::getCreateTime);
        return Result.success(systemConfigService.page(page, wrapper));
    }

    /**
     * 根据配置键获取配置值
     */
    @GetMapping("/value/{configKey}")
    public Result<String> getConfigValue(@PathVariable String configKey) {
        SystemConfig config = systemConfigService.lambdaQuery()
                .eq(SystemConfig::getConfigKey, configKey)
                .one();

        if (config == null) {
            return Result.error(404, "配置不存在");
        }
        return Result.success(config.getConfigValue());
    }

    /**
     * 批量获取配置
     */
    @PostMapping("/batch-get")
    public Result<Map<String, String>> batchGetConfigs(@RequestBody List<String> configKeys) {
        Map<String, String> configMap = new HashMap<>();

        for (String key : configKeys) {
            SystemConfig config = systemConfigService.lambdaQuery()
                    .eq(SystemConfig::getConfigKey, key)
                    .one();
            if (config != null) {
                configMap.put(key, config.getConfigValue());
            }
        }

        return Result.success(configMap);
    }

    /**
     * 添加或更新系统配置
     */
    @PostMapping("/save")
    public Result<String> saveConfig(@RequestBody SystemConfig config) {
        if (config.getConfigKey() == null || config.getConfigValue() == null) {
            return Result.error(400, "配置键和配置值不能为空");
        }

        // 检查是否已存在
        SystemConfig exist = systemConfigService.lambdaQuery()
                .eq(SystemConfig::getConfigKey, config.getConfigKey())
                .one();

        if (exist != null) {
            // 更新
            exist.setConfigValue(config.getConfigValue());
            exist.setDescription(config.getDescription());
            exist.setConfigType(config.getConfigType());
            exist.setUpdateTime(new Date());
            systemConfigService.updateById(exist);
        } else {
            // 新增
            config.setIsSystem(config.getIsSystem() == null ? 0 : config.getIsSystem());
            config.setCreateTime(new Date());
            config.setUpdateTime(new Date());
            systemConfigService.save(config);
        }

        return Result.success("保存成功");
    }

    /**
     * 删除系统配置
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteConfig(@PathVariable Long id) {
        SystemConfig config = systemConfigService.getById(id);
        if (config == null) {
            return Result.error(404, "配置不存在");
        }

        // 系统配置不允许删除
        if (config.getIsSystem() != null && config.getIsSystem() == 1) {
            return Result.error(403, "系统配置不允许删除");
        }

        systemConfigService.removeById(id);
        return Result.success("删除成功");
    }
}
