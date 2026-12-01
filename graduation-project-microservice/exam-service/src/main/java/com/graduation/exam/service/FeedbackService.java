package com.graduation.exam.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.exam.entity.Feedback;
import com.graduation.exam.mapper.FeedbackMapper;
import org.springframework.stereotype.Service;

@Service
public class FeedbackService extends ServiceImpl<FeedbackMapper, Feedback> {
}
