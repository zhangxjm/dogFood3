package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.common.Result;
import com.community.entity.Activity;
import com.community.entity.ActivityRegistration;
import com.community.entity.User;
import com.community.mapper.UserMapper;
import com.community.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;
    private final UserMapper userMapper;

    @GetMapping("/page")
    public Result<PageResult<Activity>> getPage(PageQuery query,
            @RequestParam(required = false) String activityType,
            @RequestParam(required = false) String activityStatus,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer isVolunteer) {
        return Result.success(activityService.getPage(query, activityType, activityStatus, status, isVolunteer));
    }

    @GetMapping("/upcoming")
    public Result<List<Activity>> getUpcomingActivities(@RequestParam(defaultValue = "5") int limit) {
        return Result.success(activityService.getUpcomingActivities(limit));
    }

    @GetMapping("/{id}")
    public Result<Activity> getById(@PathVariable Long id) {
        return Result.success(activityService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody Activity activity, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user != null) {
            activity.setOrganizerId(user.getId());
            activity.setOrganizerName(user.getRealName());
        }
        boolean success = activityService.create(activity);
        return success ? Result.success() : Result.error("创建失败");
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Activity activity) {
        activity.setId(id);
        boolean success = activityService.update(activity);
        return success ? Result.success() : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = activityService.deleteById(id);
        return success ? Result.success() : Result.error("删除失败");
    }

    @PutMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        boolean success = activityService.publish(id);
        return success ? Result.success() : Result.error("发布失败");
    }

    @PutMapping("/{id}/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> audit(@PathVariable Long id, @RequestParam Integer status, 
            @RequestParam(required = false) String remark) {
        boolean success = activityService.audit(id, status, remark);
        return success ? Result.success() : Result.error("审核失败");
    }

    @PostMapping("/{id}/register")
    public Result<Void> register(@PathVariable Long id, 
            @RequestParam(required = false) Integer numberOfPeople,
            Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        boolean success = activityService.register(id, user.getId(), user.getRealName(), 
                user.getPhone(), numberOfPeople != null ? numberOfPeople : 1);
        return success ? Result.success() : Result.error("报名失败");
    }

    @DeleteMapping("/{id}/register")
    public Result<Void> cancelRegistration(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        boolean success = activityService.cancelRegistration(id, user.getId());
        return success ? Result.success() : Result.error("取消报名失败");
    }

    @GetMapping("/{id}/registrations")
    public Result<List<ActivityRegistration>> getRegistrations(@PathVariable Long id) {
        return Result.success(activityService.getRegistrations(id));
    }

    @GetMapping("/{id}/my-registration")
    public Result<ActivityRegistration> getMyRegistration(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(activityService.getRegistration(id, user.getId()));
    }
}
