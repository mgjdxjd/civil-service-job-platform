// 管理员控制器：提供用户管理、角色分配、密码重置等管理员功能
package com.graduation.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.common.Result;
import com.graduation.user.entity.SysRole;
import com.graduation.user.entity.SysUser;
import com.graduation.user.service.RoleService;
import com.graduation.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 管理员 - 用户管理接口
 */
@RestController
@RequestMapping("/admin/user")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * 分页查询用户列表
     */
    @GetMapping("/list")
    public Result<Page<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long roleId
    ) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        
        // 可选条件筛选
        if (username != null && !username.isEmpty()) {
            wrapper.like(SysUser::getUsername, username);
        }
        if (roleId != null) {
            wrapper.eq(SysUser::getRoleId, roleId);
        }
        
        wrapper.orderByDesc(SysUser::getId);
        Page<SysUser> userPage = userService.page(page, wrapper);
        
        // ✅ 隐藏密码，添加角色名称
        Page<Map<String, Object>> resultPage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        List<Map<String, Object>> userList = userPage.getRecords().stream().map(user -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", user.getId());
            map.put("username", user.getUsername());
            map.put("roleId", user.getRoleId());
            map.put("major", user.getMajor());
            map.put("education", user.getEducation());
            map.put("graduateStatus", user.getGraduateStatus());
            map.put("area", user.getArea());
            map.put("status", user.getStatus());
            
            // 查询角色名称
            if (user.getRoleId() != null) {
                SysRole role = roleService.getById(user.getRoleId());
                map.put("role", role != null ? role.getRoleName() : "未知角色");
            } else {
                map.put("role", "未知角色");
            }
            
            return map;
        }).toList();
        
        resultPage.setRecords(userList);
        return Result.success(resultPage);
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = userService.getById(id);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        user.setPassword(null); // 隐藏密码
        return Result.success(user);
    }

    /**
     * 添加用户
     */
    @PostMapping
    public Result<String> addUser(@RequestBody SysUser user) {
        // 检查用户名是否已存在
        SysUser exist = userService.lambdaQuery()
                .eq(SysUser::getUsername, user.getUsername())
                .one();
        if (exist != null) {
            return Result.error(400, "用户名已存在");
        }
        
        // 密码加密
        user.setPassword(encoder.encode(user.getPassword()));
        userService.save(user);
        return Result.success("添加成功");
    }

    /**
     * 更新用户信息
     */
    @PutMapping
    public Result<String> updateUser(@RequestBody SysUser user) {
        if (user.getId() == null) {
            return Result.error(400, "用户ID不能为空");
        }
        
        SysUser exist = userService.getById(user.getId());
        if (exist == null) {
            return Result.error(404, "用户不存在");
        }
        
        // 如果提供了新密码,则加密更新
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(encoder.encode(user.getPassword()));
        } else {
            // 不更新密码
            user.setPassword(exist.getPassword());
        }
        
        userService.updateById(user);
        return Result.success("更新成功");
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        SysUser user = userService.getById(id);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        userService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 批量删除用户
     */
    @DeleteMapping("/batch")
    public Result<String> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error(400, "请选择要删除的用户");
        }
        userService.removeByIds(ids);
        return Result.success("批量删除成功");
    }

    /**
     * 重置用户密码
     */
    @PutMapping("/reset-password/{id}")
    public Result<String> resetPassword(@PathVariable Long id) {
        SysUser user = userService.getById(id);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        
        // 重置为默认密码 123456
        user.setPassword(encoder.encode("123456"));
        userService.updateById(user);
        return Result.success("密码重置成功,默认密码:123456");
    }
}