package com.graduation.user.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.user.entity.UserNotification;
import com.graduation.user.mapper.UserNotificationMapper;
import org.springframework.stereotype.Service;

@Service
public class UserNotificationService extends ServiceImpl<UserNotificationMapper, UserNotification> {
}
