package com.company.bus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.bus.annotation.OperationLog;
import com.company.bus.common.Result;
import com.company.bus.entity.SysUser;
import com.company.bus.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @Autowired
    private SysUserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:user')")
    public Result<Page<SysUser>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Integer status) {
        
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(username)) {
            wrapper.like(SysUser::getUsername, username);
        }
        if (StringUtils.hasText(realName)) {
            wrapper.like(SysUser::getRealName, realName);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        
        Page<SysUser> result = userMapper.selectPage(page, wrapper);
        return Result.success(result);
    }
    
    @GetMapping("/list")
    public Result<List<SysUser>> list() {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getStatus, 1);
        wrapper.orderByAsc(SysUser::getRealName);
        
        List<SysUser> list = userMapper.selectList(wrapper);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = userMapper.selectById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }
    
    @PostMapping
    @OperationLog(module = "用户管理", operation = "新增用户")
    @PreAuthorize("hasAuthority('system:user')")
    public Result<String> add(@RequestBody SysUser user) {
        SysUser existing = userMapper.selectOne(
            new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, user.getUsername())
        );
        if (existing != null) {
            return Result.error("用户名已存在");
        }
        
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        
        userMapper.insert(user);
        return Result.success("新增成功");
    }
    
    @PutMapping
    @OperationLog(module = "用户管理", operation = "编辑用户")
    @PreAuthorize("hasAuthority('system:user')")
    public Result<String> update(@RequestBody SysUser user) {
        SysUser existing = userMapper.selectOne(
            new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, user.getUsername())
                .ne(SysUser::getId, user.getId())
        );
        if (existing != null) {
            return Result.error("用户名已存在");
        }
        
        SysUser oldUser = userMapper.selectById(user.getId());
        if (StringUtils.hasText(user.getPassword()) && !user.getPassword().equals(oldUser.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null);
        }
        
        userMapper.updateById(user);
        return Result.success("更新成功");
    }
    
    @DeleteMapping("/{id}")
    @OperationLog(module = "用户管理", operation = "删除用户")
    @PreAuthorize("hasAuthority('system:user')")
    public Result<String> delete(@PathVariable Long id) {
        userMapper.deleteById(id);
        return Result.success("删除成功");
    }
    
    @PutMapping("/resetPassword/{id}")
    @OperationLog(module = "用户管理", operation = "重置密码")
    @PreAuthorize("hasAuthority('system:user')")
    public Result<String> resetPassword(@PathVariable Long id) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(user);
        return Result.success("密码已重置为：123456");
    }
}
