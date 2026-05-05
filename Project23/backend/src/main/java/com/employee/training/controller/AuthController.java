package com.employee.training.controller;

import com.employee.training.common.Result;
import com.employee.training.entity.User;
import com.employee.training.security.JwtTokenUtil;
import com.employee.training.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtTokenUtil jwtTokenUtil;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        User user = userService.getByUsername(request.getUsername());
        
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        if (user.getStatus() == 0) {
            return Result.error("用户已被禁用");
        }
        
        if (!userService.checkPassword(user, request.getPassword())) {
            return Result.error("密码错误");
        }
        
        String token = jwtTokenUtil.generateToken(user.getUsername(), user.getRole());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", buildUserInfo(user));
        
        return Result.success("登录成功", result);
    }

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        User existing = userService.getByUsername(request.getUsername());
        if (existing != null) {
            return Result.error("用户名已存在");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setRealName(request.getRealName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole(User.ROLE_USER);
        user.setStatus(1);
        
        userService.register(user);
        return Result.success();
    }

    @GetMapping("/me")
    public Result<Map<String, Object>> getCurrentUser() {
        User user = userService.getCurrentUser();
        if (user == null) {
            return Result.error(401, "未登录");
        }
        return Result.success(buildUserInfo(user));
    }

    private Map<String, Object> buildUserInfo(User user) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", user.getId());
        info.put("username", user.getUsername());
        info.put("realName", user.getRealName());
        info.put("email", user.getEmail());
        info.put("phone", user.getPhone());
        info.put("avatar", user.getAvatar());
        info.put("role", user.getRole());
        info.put("status", user.getStatus());
        return info;
    }

    @Data
    public static class LoginRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;
        
        @NotBlank(message = "密码不能为空")
        private String password;
    }

    @Data
    public static class RegisterRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;
        
        @NotBlank(message = "密码不能为空")
        private String password;
        
        private String realName;
        private String email;
        private String phone;
    }
}
