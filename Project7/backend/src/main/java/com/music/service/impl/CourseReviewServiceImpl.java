package com.music.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.entity.CourseReview;
import com.music.mapper.CourseReviewMapper;
import com.music.service.CourseReviewService;
import org.springframework.stereotype.Service;

@Service
public class CourseReviewServiceImpl extends ServiceImpl<CourseReviewMapper, CourseReview> implements CourseReviewService {
}
