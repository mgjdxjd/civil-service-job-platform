package com.graduation.user.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.user.entity.SysRole;
import com.graduation.user.mapper.RoleMapper;
import org.springframework.stereotype.Service;

@Service
public class RoleService extends ServiceImpl<RoleMapper, SysRole> {
}
