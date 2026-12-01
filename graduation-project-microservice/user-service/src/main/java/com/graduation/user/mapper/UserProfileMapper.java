package com.graduation.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.graduation.user.entity.UserProfile;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserProfileMapper extends BaseMapper<UserProfile> {
}
