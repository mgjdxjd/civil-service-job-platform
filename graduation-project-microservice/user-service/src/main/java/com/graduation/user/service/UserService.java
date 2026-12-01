// 用户服务类：实现用户管理相关的业务逻辑
package com.graduation.user.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.user.entity.SysUser;
import com.graduation.user.mapper.UserMapper;
import org.springframework.stereotype.Service;

@Service
public class UserService extends ServiceImpl<UserMapper, SysUser> {
    // 后续可以在这里添加自定义查询方法
}
