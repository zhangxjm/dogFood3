package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.common.Result;
import com.community.entity.User;
import com.community.entity.VolunteerInfo;
import com.community.entity.VolunteerServiceRecord;
import com.community.mapper.UserMapper;
import com.community.service.VolunteerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/volunteer")
@RequiredArgsConstructor
public class VolunteerController {

    private final VolunteerService volunteerService;
    private final UserMapper userMapper;

    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<VolunteerInfo>> getPage(PageQuery query,
            @RequestParam(required = false) Integer status) {
        return Result.success(volunteerService.getPage(query, status));
    }

    @GetMapping("/{id}")
    public Result<VolunteerInfo> getById(@PathVariable Long id) {
        return Result.success(volunteerService.getById(id));
    }

    @GetMapping("/my")
    public Result<VolunteerInfo> getMyInfo(Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(volunteerService.getByUserId(user.getId()));
    }

    @PostMapping("/apply")
    public Result<Void> apply(@RequestBody VolunteerInfo volunteerInfo, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        VolunteerInfo exist = volunteerService.getByUserId(user.getId());
        if (exist != null) {
            return Result.error("您已提交过志愿者申请");
        }
        
        volunteerInfo.setUserId(user.getId());
        volunteerInfo.setVolunteerName(user.getRealName());
        boolean success = volunteerService.apply(volunteerInfo);
        return success ? Result.success() : Result.error("申请失败");
    }

    @PutMapping("/{id}/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> audit(@PathVariable Long id, 
            @RequestParam Integer status,
            @RequestParam(required = false) String auditRemark,
            Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        boolean success = volunteerService.audit(id, user.getId(), status, auditRemark);
        return success ? Result.success() : Result.error("审核失败");
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody VolunteerInfo volunteerInfo, 
            Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        volunteerInfo.setId(id);
        volunteerInfo.setUserId(user.getId());
        boolean success = volunteerService.update(volunteerInfo);
        return success ? Result.success() : Result.error("更新失败");
    }

    @GetMapping("/records")
    public Result<PageResult<VolunteerServiceRecord>> getServiceRecords(PageQuery query,
            @RequestParam(required = false) Long volunteerId,
            Authentication authentication) {
        if (volunteerId == null) {
            String username = authentication.getName();
            User user = userMapper.selectOne(
                    new LambdaQueryWrapper<User>().eq(User::getUsername, username)
            );
            if (user == null) {
                return Result.error("用户不存在");
            }
            VolunteerInfo volunteer = volunteerService.getByUserId(user.getId());
            if (volunteer == null) {
                return Result.error("您还不是志愿者");
            }
            volunteerId = volunteer.getId();
        }
        return Result.success(volunteerService.getServiceRecords(query, volunteerId));
    }

    @PostMapping("/record")
    public Result<Void> addServiceRecord(@RequestBody VolunteerServiceRecord record, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        VolunteerInfo volunteer = volunteerService.getByUserId(user.getId());
        if (volunteer == null) {
            return Result.error("您还不是志愿者");
        }
        record.setVolunteerId(volunteer.getId());
        boolean success = volunteerService.addServiceRecord(record);
        return success ? Result.success() : Result.error("添加失败");
    }

    @PutMapping("/record/{recordId}/confirm")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> confirmServiceRecord(@PathVariable Long recordId, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        boolean success = volunteerService.confirmServiceRecord(recordId, user.getId());
        return success ? Result.success() : Result.error("确认失败");
    }
}
