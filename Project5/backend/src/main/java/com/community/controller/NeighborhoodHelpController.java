package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.common.Result;
import com.community.entity.NeighborhoodHelp;
import com.community.entity.User;
import com.community.mapper.UserMapper;
import com.community.service.NeighborhoodHelpService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/help")
@RequiredArgsConstructor
public class NeighborhoodHelpController {

    private final NeighborhoodHelpService neighborhoodHelpService;
    private final UserMapper userMapper;

    @GetMapping("/page")
    public Result<PageResult<NeighborhoodHelp>> getPage(PageQuery query,
            @RequestParam(required = false) String helpType,
            @RequestParam(required = false) String status) {
        return Result.success(neighborhoodHelpService.getPage(query, helpType, status));
    }

    @GetMapping("/latest")
    public Result<List<NeighborhoodHelp>> getLatest(@RequestParam(defaultValue = "5") int limit) {
        return Result.success(neighborhoodHelpService.getLatest(limit));
    }

    @GetMapping("/{id}")
    public Result<NeighborhoodHelp> getById(@PathVariable Long id) {
        return Result.success(neighborhoodHelpService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody NeighborhoodHelp help, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        help.setUserId(user.getId());
        help.setUserName(user.getRealName());
        help.setPhone(user.getPhone());
        boolean success = neighborhoodHelpService.create(help);
        return success ? Result.success() : Result.error("发布失败");
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody NeighborhoodHelp help, 
            Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        help.setId(id);
        help.setUserId(user.getId());
        boolean success = neighborhoodHelpService.update(help);
        return success ? Result.success() : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        boolean success = neighborhoodHelpService.deleteById(id, user.getId());
        return success ? Result.success() : Result.error("删除失败");
    }

    @PutMapping("/{id}/accept")
    public Result<Void> accept(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        boolean success = neighborhoodHelpService.accept(id, user.getId(), user.getRealName(), user.getPhone());
        return success ? Result.success() : Result.error("接受帮助失败");
    }

    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id, 
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) String comment,
            Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        boolean success = neighborhoodHelpService.complete(id, user.getId(), rating, comment);
        return success ? Result.success() : Result.error("完成帮助失败");
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        boolean success = neighborhoodHelpService.cancel(id, user.getId());
        return success ? Result.success() : Result.error("取消失败");
    }
}
