package com.carmaint.controller;

import cn.hutool.crypto.digest.MD5;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.carmaint.common.Result;
import com.carmaint.entity.Employee;
import com.carmaint.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "登录管理")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LoginController {

    private final EmployeeService employeeService;

    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginDTO loginDTO) {
        Employee employee = employeeService.getOne(
                new LambdaQueryWrapper<Employee>()
                        .eq(Employee::getUsername, loginDTO.getUsername())
                        .eq(Employee::getStatus, 1)
        );
        
        if (employee == null) {
            return Result.error("用户不存在或已禁用");
        }
        
        String md5Password = MD5.create().digestHex(loginDTO.getPassword());
        if (!md5Password.equals(employee.getPassword())) {
            return Result.error("密码错误");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", employee.getId());
        result.put("empNo", employee.getEmpNo());
        result.put("empName", employee.getEmpName());
        result.put("role", employee.getRole());
        result.put("position", employee.getPosition());
        result.put("department", employee.getDepartment());
        
        return Result.success(result);
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    @Data
    public static class LoginDTO {
        private String username;
        private String password;
    }
}
