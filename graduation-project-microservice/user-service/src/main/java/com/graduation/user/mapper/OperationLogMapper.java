package com.graduation.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.graduation.user.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}
