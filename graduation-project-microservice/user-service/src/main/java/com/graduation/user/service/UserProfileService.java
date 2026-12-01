package com.graduation.user.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.user.entity.UserProfile;
import com.graduation.user.mapper.UserProfileMapper;
import org.springframework.stereotype.Service;

@Service
public class UserProfileService extends ServiceImpl<UserProfileMapper, UserProfile> {
}
