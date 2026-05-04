package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.common.Result;
import com.community.entity.ConvenienceInfo;
import com.community.entity.User;
import com.community.mapper.UserMapper;
import com.community.service.ConvenienceInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/convenience")
@RequiredArgsConstructor
public class ConvenienceInfoController {

    private final ConvenienceInfoService convenienceInfoService;
    private final UserMapper userMapper;

    @GetMapping("/page")
    public Result<PageResult<ConvenienceInfo>> getPage(PageQuery query,
            @RequestParam(required = false) String infoType,
            @RequestParam(required = false) Integer status) {
        return Result.success(convenienceInfoService.getPage(query, infoType, status));
    }

    @GetMapping("/latest")
    public Result<List<ConvenienceInfo>> getLatest(@RequestParam(defaultValue = "5") int limit) {
        return Result.success(convenienceInfoService.getLatest(limit));
    }

    @GetMapping("/{id}")
    public Result<ConvenienceInfo> getById(@PathVariable Long id) {
        return Result.success(convenienceInfoService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> create(@RequestBody ConvenienceInfo info, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user != null) {
            info.setPublisherId(user.getId());
            info.setPublisherName(user.getRealName());
        }
        boolean success = convenienceInfoService.create(info);
        return success ? Result.success() : Result.error("创建失败");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> update(@PathVariable Long id, @RequestBody ConvenienceInfo info) {
        info.setId(id);
        boolean success = convenienceInfoService.update(info);
        return success ? Result.success() : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = convenienceInfoService.deleteById(id);
        return success ? Result.success() : Result.error("删除失败");
    }

    @PutMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> publish(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        boolean success = convenienceInfoService.publish(id, user.getId(), user.getRealName());
        return success ? Result.success() : Result.error("发布失败");
    }

    @PutMapping("/{id}/offline")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> offline(@PathVariable Long id) {
        boolean success = convenienceInfoService.offline(id);
        return success ? Result.success() : Result.error("下架失败");
    }

    @PutMapping("/{id}/top")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateTop(@PathVariable Long id, @RequestParam Integer isTop) {
        boolean success = convenienceInfoService.updateTop(id, isTop);
        return success ? Result.success() : Result.error("操作失败");
    }
}
