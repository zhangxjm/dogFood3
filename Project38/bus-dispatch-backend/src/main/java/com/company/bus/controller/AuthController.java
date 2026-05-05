package com.company.bus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.bus.annotation.OperationLog;
import com.company.bus.common.Result;
import com.company.bus.entity.SysPermission;
import com.company.bus.entity.SysUser;
import com.company.bus.mapper.SysPermissionMapper;
import com.company.bus.mapper.SysUserMapper;
import com.company.bus.security.JwtTokenUtil;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtTokenUtil jwtTokenUtil;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    @Autowired
    private SysUserMapper sysUserMapper;
    
    @Autowired
    private SysPermissionMapper sysPermissionMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @PostMapping("/login")
    @OperationLog(module = "认证", operation = "用户登录")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtTokenUtil.generateToken(userDetails);
        
        SysUser user = sysUserMapper.selectOne(
            new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername())
        );
        
        List<String> roles = sysUserMapper.selectRolesByUserId(user.getId());
        List<SysPermission> permissions = sysPermissionMapper.selectPermissionsByUserId(user.getId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        result.put("roles", roles);
        result.put("permissions", buildMenuTree(permissions));
        
        return Result.success("登录成功", result);
    }
    
    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        SysUser user = sysUserMapper.selectOne(
            new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        
        List<String> roles = sysUserMapper.selectRolesByUserId(user.getId());
        List<String> permissions = sysUserMapper.selectPermissionsByUserId(user.getId());
        List<SysPermission> menus = sysPermissionMapper.selectPermissionsByUserId(user.getId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("roles", roles);
        result.put("permissions", permissions);
        result.put("menus", buildMenuTree(menus));
        
        return Result.success(result);
    }
    
    @PostMapping("/register")
    @OperationLog(module = "认证", operation = "用户注册")
    public Result<String> register(@RequestBody RegisterRequest request) {
        SysUser existing = sysUserMapper.selectOne(
            new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername())
        );
        if (existing != null) {
            return Result.error("用户名已存在");
        }
        
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setDepartment(request.getDepartment());
        user.setStatus(1);
        
        sysUserMapper.insert(user);
        
        return Result.success("注册成功");
    }
    
    @PostMapping("/logout")
    @OperationLog(module = "认证", operation = "用户登出")
    public Result<String> logout() {
        SecurityContextHolder.clearContext();
        return Result.success("登出成功");
    }
    
    private List<SysPermission> buildMenuTree(List<SysPermission> permissions) {
        List<SysPermission> menus = permissions.stream()
            .filter(p -> p.getPermissionType() == 1)
            .collect(Collectors.toList());
        
        Map<Long, SysPermission> menuMap = menus.stream()
            .collect(Collectors.toMap(SysPermission::getId, m -> m));
        
        return menus.stream()
            .filter(m -> m.getParentId() == 0)
            .peek(m -> buildChildren(m, menuMap))
            .collect(Collectors.toList());
    }
    
    private void buildChildren(SysPermission parent, Map<Long, SysPermission> menuMap) {
        List<SysPermission> children = menuMap.values().stream()
            .filter(m -> m.getParentId().equals(parent.getId()))
            .peek(m -> buildChildren(m, menuMap))
            .collect(Collectors.toList());
        parent.setChildren(children);
    }
    
    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }
    
    @Data
    public static class RegisterRequest {
        private String username;
        private String password;
        private String realName;
        private String phone;
        private String department;
    }
}
