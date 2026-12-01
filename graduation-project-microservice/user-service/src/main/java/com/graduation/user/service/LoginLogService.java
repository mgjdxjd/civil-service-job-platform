package com.graduation.user.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.user.entity.LoginLog;
import com.graduation.user.mapper.LoginLogMapper;
import org.springframework.stereotype.Service;

@Service
public class LoginLogService extends ServiceImpl<LoginLogMapper, LoginLog> {
}
