// 用户控制器：处理用户注册、登录、信息查询等基础用户操作
package com.graduation.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.common.JwtUtil;
import com.graduation.common.Result;
import com.graduation.user.entity.SysUser;
import com.graduation.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private BCryptPasswordEncoder encoder;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<String> register(@RequestBody SysUser user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error(400, "用户名和密码不能为空");
        }

        // 检查用户名是否已存在
        long count = userService.lambdaQuery().eq(SysUser::getUsername, user.getUsername()).count();
        if (count > 0) {
            return Result.error(400, "用户名已存在");
        }

        // ✅ 新增：设置默认值，防止数据库非空字段报错
        if (user.getRoleId() == null) {
            user.setRoleId(1L); // 默认为普通用户
        }
        if (user.getStatus() == null) {
            user.setStatus(1); // 默认为启用状态
        }

        // 密码加密
        user.setPassword(encoder.encode(user.getPassword()));

        try {
            userService.save(user);
            return Result.success("注册成功");
        } catch (Exception e) {
            // 打印详细错误日志，方便排查数据库问题
            e.printStackTrace();
            return Result.error(500, "注册失败：" + e.getMessage());
        }
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<String> login(@RequestBody SysUser user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error(400, "用户名和密码不能为空");
        }

        SysUser existUser = userService.lambdaQuery().eq(SysUser::getUsername, user.getUsername()).one();
        if (existUser == null) {
            return Result.error(400, "用户名不存在");
        }

        if (!encoder.matches(user.getPassword(), existUser.getPassword())) {
            return Result.error(400, "密码错误");
        }

        String roleCode = existUser.getRoleId() != null && existUser.getRoleId() == 3 ? "ADMIN" : "USER";
        String token = JwtUtil.createToken(existUser.getId(), roleCode);
        return Result.success(token);
    }

    /**
     * 获取用户信息（前端调用）
     */
    @GetMapping("/info/{userId}")
    public Result<SysUser> getUserInfo(@PathVariable Long userId) {
        SysUser user = userService.getById(userId);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 根据用户名查询用户
     */
    @GetMapping("/username/{username}")
    public Result<SysUser> getByUsername(@PathVariable String username) {
        SysUser user = userService.lambdaQuery().eq(SysUser::getUsername, username).one();
        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 分页查询用户列表（管理员）
     */
    @GetMapping("/list")
    public Result<Page<SysUser>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long roleId
    ) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();

        if (username != null && !username.isEmpty()) {
            wrapper.like(SysUser::getUsername, username);
        }
        if (roleId != null) {
            wrapper.eq(SysUser::getRoleId, roleId);
        }

        wrapper.orderByDesc(SysUser::getId);
        Page<SysUser> result = userService.page(page, wrapper);

        result.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(result);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/update")
    public Result<String> updateUser(@RequestBody SysUser user) {
        if (user.getId() == null) {
            return Result.error(400, "用户ID不能为空");
        }

        SysUser exist = userService.getById(user.getId());
        if (exist == null) {
            return Result.error(404, "用户不存在");
        }

        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(encoder.encode(user.getPassword()));
        } else {
            user.setPassword(null);
        }

        userService.updateById(user);
        return Result.success("更新成功");
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        userService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 获取用户总数（供Feign调用）
     */
    @GetMapping("/count")
    public Result<Long> getUserCount() {
        long count = userService.count();
        return Result.success(count);
    }
}