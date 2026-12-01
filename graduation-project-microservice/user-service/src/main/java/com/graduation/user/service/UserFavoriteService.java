package com.graduation.user.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.user.entity.UserFavorite;
import com.graduation.user.mapper.UserFavoriteMapper;
import org.springframework.stereotype.Service;

@Service
public class UserFavoriteService extends ServiceImpl<UserFavoriteMapper, UserFavorite> {
}
