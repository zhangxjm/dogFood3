package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.common.Result;
import com.community.dto.FeedbackDTO;
import com.community.dto.ReplyDTO;
import com.community.entity.ComplaintSuggestion;
import com.community.entity.User;
import com.community.mapper.UserMapper;
import com.community.service.ComplaintSuggestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/complaint")
@RequiredArgsConstructor
public class ComplaintSuggestionController {

    private final ComplaintSuggestionService complaintSuggestionService;
    private final UserMapper userMapper;

    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<ComplaintSuggestion>> getPage(PageQuery query,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        return Result.success(complaintSuggestionService.getPage(query, type, status, null));
    }

    @GetMapping("/my")
    public Result<PageResult<ComplaintSuggestion>> getMyPage(PageQuery query, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(complaintSuggestionService.getPage(query, null, null, user.getId()));
    }

    @GetMapping("/{id}")
    public Result<ComplaintSuggestion> getById(@PathVariable Long id) {
        return Result.success(complaintSuggestionService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody ComplaintSuggestion cs, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        cs.setUserId(user.getId());
        cs.setUserName(cs.getAnonymous() != null && cs.getAnonymous() == 1 ? "匿名用户" : user.getRealName());
        cs.setPhone(cs.getAnonymous() != null && cs.getAnonymous() == 1 ? null : user.getPhone());
        boolean success = complaintSuggestionService.create(cs);
        return success ? Result.success() : Result.error("提交失败");
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ComplaintSuggestion cs) {
        cs.setId(id);
        boolean success = complaintSuggestionService.update(cs);
        return success ? Result.success() : Result.error("更新失败");
    }

    @PutMapping("/{id}/process")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> process(@PathVariable Long id) {
        boolean success = complaintSuggestionService.process(id);
        return success ? Result.success() : Result.error("处理失败");
    }

    @PutMapping("/{id}/reply")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> reply(@PathVariable Long id, @RequestBody ReplyDTO dto, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        boolean success = complaintSuggestionService.reply(id, user.getId(), user.getRealName(), dto.getReplyContent());
        return success ? Result.success() : Result.error("回复失败");
    }

    @PutMapping("/{id}/feedback")
    public Result<Void> feedback(@PathVariable Long id, @RequestBody FeedbackDTO dto, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        boolean success = complaintSuggestionService.feedback(id, user.getId(), dto.getIsSatisfied(), dto.getFeedback());
        return success ? Result.success() : Result.error("反馈失败");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = complaintSuggestionService.deleteById(id);
        return success ? Result.success() : Result.error("删除失败");
    }
}
