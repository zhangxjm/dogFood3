package com.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.entity.Activity;
import com.community.entity.ActivityRegistration;
import com.community.mapper.ActivityMapper;
import com.community.mapper.ActivityRegistrationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityMapper activityMapper;
    private final ActivityRegistrationMapper registrationMapper;

    public PageResult<Activity> getPage(PageQuery query, String activityType, 
            String activityStatus, Integer status, Integer isVolunteer) {
        Page<Activity> page = new Page<>(query.getCurrent(), query.getSize());
        
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getDeleted, 0);
        
        if (StringUtils.hasText(activityType)) {
            wrapper.eq(Activity::getActivityType, activityType);
        }
        
        if (StringUtils.hasText(activityStatus)) {
            wrapper.eq(Activity::getActivityStatus, activityStatus);
        }
        
        if (status != null) {
            wrapper.eq(Activity::getStatus, status);
        }
        
        if (isVolunteer != null) {
            wrapper.eq(Activity::getIsVolunteer, isVolunteer);
        }
        
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(Activity::getActivityName, query.getKeyword())
                    .or()
                    .like(Activity::getDescription, query.getKeyword())
            );
        }
        
        wrapper.orderByDesc(Activity::getStartTime)
               .orderByDesc(Activity::getCreateTime);
        
        Page<Activity> result = activityMapper.selectPage(page, wrapper);
        
        return new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent(),
                result.getPages()
        );
    }

    public List<Activity> getUpcomingActivities(int limit) {
        LocalDateTime now = LocalDateTime.now();
        return activityMapper.selectList(
                new LambdaQueryWrapper<Activity>()
                        .eq(Activity::getDeleted, 0)
                        .eq(Activity::getStatus, 1)
                        .in(Activity::getActivityStatus, "published", "registration", "ongoing")
                        .ge(Activity::getEndTime, now)
                        .orderByAsc(Activity::getStartTime)
                        .last("LIMIT " + limit)
        );
    }

    public Activity getById(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity != null && activity.getViewCount() != null) {
            activity.setViewCount(activity.getViewCount() + 1);
            activityMapper.updateById(activity);
        }
        return activity;
    }

    public boolean create(Activity activity) {
        activity.setActivityStatus("draft");
        activity.setCurrentParticipants(0);
        activity.setViewCount(0);
        return activityMapper.insert(activity) > 0;
    }

    public boolean update(Activity activity) {
        return activityMapper.updateById(activity) > 0;
    }

    public boolean deleteById(Long id) {
        Activity activity = new Activity();
        activity.setId(id);
        activity.setDeleted(1);
        return activityMapper.updateById(activity) > 0;
    }

    public boolean publish(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            return false;
        }
        activity.setStatus(1);
        activity.setActivityStatus("published");
        return activityMapper.updateById(activity) > 0;
    }

    public boolean audit(Long id, Integer status, String remark) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            return false;
        }
        activity.setStatus(status);
        return activityMapper.updateById(activity) > 0;
    }

    @Transactional
    public boolean register(Long activityId, Long userId, String userName, String phone, Integer numberOfPeople) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            return false;
        }
        
        ActivityRegistration exist = registrationMapper.selectOne(
                new LambdaQueryWrapper<ActivityRegistration>()
                        .eq(ActivityRegistration::getActivityId, activityId)
                        .eq(ActivityRegistration::getUserId, userId)
                        .eq(ActivityRegistration::getDeleted, 0)
        );
        
        if (exist != null) {
            return false;
        }
        
        if (activity.getMaxParticipants() != null && activity.getMaxParticipants() > 0) {
            if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
                return false;
            }
        }
        
        ActivityRegistration registration = new ActivityRegistration();
        registration.setActivityId(activityId);
        registration.setUserId(userId);
        registration.setUserName(userName);
        registration.setPhone(phone);
        registration.setNumberOfPeople(numberOfPeople);
        registration.setRegistrationTime(LocalDateTime.now());
        registration.setStatus(1);
        
        if (registrationMapper.insert(registration) > 0) {
            activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
            activityMapper.updateById(activity);
            return true;
        }
        return false;
    }

    @Transactional
    public boolean cancelRegistration(Long activityId, Long userId) {
        ActivityRegistration registration = registrationMapper.selectOne(
                new LambdaQueryWrapper<ActivityRegistration>()
                        .eq(ActivityRegistration::getActivityId, activityId)
                        .eq(ActivityRegistration::getUserId, userId)
                        .eq(ActivityRegistration::getDeleted, 0)
        );
        
        if (registration == null) {
            return false;
        }
        
        registration.setStatus(0);
        if (registrationMapper.updateById(registration) > 0) {
            Activity activity = activityMapper.selectById(activityId);
            if (activity != null && activity.getCurrentParticipants() > 0) {
                activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
                activityMapper.updateById(activity);
            }
            return true;
        }
        return false;
    }

    public List<ActivityRegistration> getRegistrations(Long activityId) {
        return registrationMapper.selectList(
                new LambdaQueryWrapper<ActivityRegistration>()
                        .eq(ActivityRegistration::getActivityId, activityId)
                        .eq(ActivityRegistration::getDeleted, 0)
                        .orderByDesc(ActivityRegistration::getRegistrationTime)
        );
    }

    public ActivityRegistration getRegistration(Long activityId, Long userId) {
        return registrationMapper.selectOne(
                new LambdaQueryWrapper<ActivityRegistration>()
                        .eq(ActivityRegistration::getActivityId, activityId)
                        .eq(ActivityRegistration::getUserId, userId)
                        .eq(ActivityRegistration::getDeleted, 0)
        );
    }
}
