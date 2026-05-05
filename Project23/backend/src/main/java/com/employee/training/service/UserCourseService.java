package com.employee.training.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.employee.training.entity.UserCourse;

public interface UserCourseService extends IService<UserCourse> {
    
    void startLearn(Long courseId);
    
    void updateProgress(Long courseId, Integer progress, Integer learnDuration);
    
    Page<UserCourse> pageUserCourses(Page<UserCourse> page, Long userId, Integer isCompleted);
    
    UserCourse getByUserIdAndCourseId(Long userId, Long courseId);
}
