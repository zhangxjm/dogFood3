package com.billiard.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.billiard.common.Result;
import com.billiard.entity.User;
import com.billiard.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<User>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String role) {
        Page<User> page = userService.pageUser(current, size, username, role);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> create(@RequestBody User user) {
        boolean result = userService.createUser(user);
        return Result.success(result);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> update(@RequestBody User user) {
        boolean result = userService.updateUser(user);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = userService.removeById(id);
        return Result.success(result);
    }

    @PostMapping("/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> resetPassword(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        String newPassword = params.get("newPassword").toString();
        boolean result = userService.resetPassword(userId, newPassword);
        return Result.success(result);
    }
}
