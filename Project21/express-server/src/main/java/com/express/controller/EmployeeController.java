package com.express.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.express.common.Result;
import com.express.entity.Employee;
import com.express.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employee")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EmployeeController {
    
    private final EmployeeService employeeService;
    
    @PostMapping("/login")
    public Result<Employee> login(@RequestParam String username, @RequestParam String password) {
        Employee employee = employeeService.login(username, password);
        if (employee == null) {
            return Result.error("用户名或密码错误");
        }
        employee.setPassword(null);
        return Result.success(employee);
    }
    
    @GetMapping("/{id}")
    public Result<Employee> getById(@PathVariable Long id) {
        Employee employee = employeeService.getById(id);
        if (employee != null) {
            employee.setPassword(null);
        }
        return Result.success(employee);
    }
    
    @GetMapping("/page")
    public Result<Page<Employee>> pageQuery(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        Page<Employee> page = employeeService.pageQuery(pageNum, pageSize, keyword);
        page.getRecords().forEach(e -> e.setPassword(null));
        return Result.success(page);
    }
    
    @PostMapping
    public Result<Boolean> create(@RequestBody Employee employee) {
        boolean created = employeeService.createEmployee(employee);
        return Result.success(created);
    }
    
    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody Employee employee) {
        employee.setId(id);
        employee.setPassword(null);
        boolean updated = employeeService.updateById(employee);
        return Result.success(updated);
    }
    
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean deleted = employeeService.removeById(id);
        return Result.success(deleted);
    }
    
    @PostMapping("/reset-password/{id}")
    public Result<Boolean> resetPassword(@PathVariable Long id, @RequestParam String newPassword) {
        boolean result = employeeService.resetPassword(id, newPassword);
        return Result.success(result);
    }
}
