package com.employee.training.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.employee.training.entity.Course;
import com.employee.training.entity.UserCourse;
import com.employee.training.mapper.UserCourseMapper;
import com.employee.training.service.CourseService;
import com.employee.training.service.UserCourseService;
import com.employee.training.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserCourseServiceImpl extends ServiceImpl<UserCourseMapper, UserCourse> implements UserCourseService {

    private final UserService userService;
    private final CourseService courseService;

    @Override
    public void startLearn(Long courseId) {
        Long userId = userService.getCurrentUser().getId();
        UserCourse userCourse = getByUserIdAndCourseId(userId, courseId);
        
        if (userCourse == null) {
            userCourse = new UserCourse();
            userCourse.setUserId(userId);
            userCourse.setCourseId(courseId);
            userCourse.setProgress(0);
            userCourse.setLearnDuration(0);
            userCourse.setIsCompleted(0);
            this.save(userCourse);
        }
    }

    @Override
    public void updateProgress(Long courseId, Integer progress, Integer learnDuration) {
        Long userId = userService.getCurrentUser().getId();
        UserCourse userCourse = getByUserIdAndCourseId(userId, courseId);
        
        if (userCourse != null) {
            if (progress != null) {
                userCourse.setProgress(Math.min(100, Math.max(0, progress)));
                if (userCourse.getProgress() >= 100) {
                    userCourse.setIsCompleted(1);
                }
            }
            if (learnDuration != null) {
                userCourse.setLearnDuration((userCourse.getLearnDuration() == null ? 0 : userCourse.getLearnDuration()) + learnDuration);
            }
            userCourse.setLastLearnTime(LocalDateTime.now());
            this.updateById(userCourse);
        }
    }

    @Override
    public Page<UserCourse> pageUserCourses(Page<UserCourse> page, Long userId, Integer isCompleted) {
        LambdaQueryWrapper<UserCourse> wrapper = new LambdaQueryWrapper<UserCourse>()
                .eq(UserCourse::getUserId, userId)
                .eq(isCompleted != null, UserCourse::getIsCompleted, isCompleted)
                .orderByDesc(UserCourse::getLastLearnTime)
                .orderByDesc(UserCourse::getCreateTime);

        Page<UserCourse> resultPage = this.page(page, wrapper);

        if (!resultPage.getRecords().isEmpty()) {
            List<Long> courseIds = resultPage.getRecords().stream()
                    .map(UserCourse::getCourseId)
                    .distinct()
                    .collect(Collectors.toList());

            if (!courseIds.isEmpty()) {
                Map<Long, Course> courseMap = courseService.listByIds(courseIds).stream()
                        .collect(Collectors.toMap(Course::getId, Function.identity()));

                resultPage.getRecords().forEach(uc -> {
                    Course course = courseMap.get(uc.getCourseId());
                    if (course != null) {
                        uc.setCourseName(course.getCourseName());
                        uc.setCoverImage(course.getCoverImage());
                        uc.setCourseDuration(course.getDuration());
                    }
                });
            }
        }

        return resultPage;
    }

    @Override
    public UserCourse getByUserIdAndCourseId(Long userId, Long courseId) {
        return this.getOne(new LambdaQueryWrapper<UserCourse>()
                .eq(UserCourse::getUserId, userId)
                .eq(UserCourse::getCourseId, courseId));
    }
}
