package com.graduation.user.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.user.entity.OperationLog;
import com.graduation.user.mapper.OperationLogMapper;
import org.springframework.stereotype.Service;

@Service
public class OperationLogService extends ServiceImpl<OperationLogMapper, OperationLog> {
}
