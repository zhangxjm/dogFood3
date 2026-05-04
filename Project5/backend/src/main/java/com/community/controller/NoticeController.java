package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.common.Result;
import com.community.entity.Notice;
import com.community.entity.User;
import com.community.mapper.UserMapper;
import com.community.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notice")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;
    private final UserMapper userMapper;

    @GetMapping("/page")
    public Result<PageResult<Notice>> getPage(PageQuery query, 
            @RequestParam(required = false) String noticeType,
            @RequestParam(required = false) Integer status) {
        return Result.success(noticeService.getPage(query, noticeType, status));
    }

    @GetMapping("/latest")
    public Result<List<Notice>> getLatestNotices(@RequestParam(defaultValue = "5") int limit) {
        return Result.success(noticeService.getLatestNotices(limit));
    }

    @GetMapping("/{id}")
    public Result<Notice> getById(@PathVariable Long id) {
        return Result.success(noticeService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> create(@RequestBody Notice notice, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user != null) {
            notice.setPublisherId(user.getId());
            notice.setPublisherName(user.getRealName());
        }
        boolean success = noticeService.create(notice);
        return success ? Result.success() : Result.error("创建失败");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> update(@PathVariable Long id, @RequestBody Notice notice) {
        notice.setId(id);
        boolean success = noticeService.update(notice);
        return success ? Result.success() : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = noticeService.deleteById(id);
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
        boolean success = noticeService.publish(id, user.getId(), user.getRealName());
        return success ? Result.success() : Result.error("发布失败");
    }

    @PutMapping("/{id}/offline")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> offline(@PathVariable Long id) {
        boolean success = noticeService.offline(id);
        return success ? Result.success() : Result.error("下架失败");
    }

    @PutMapping("/{id}/top")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateTop(@PathVariable Long id, @RequestParam Integer isTop) {
        boolean success = noticeService.updateTop(id, isTop);
        return success ? Result.success() : Result.error("操作失败");
    }
}
