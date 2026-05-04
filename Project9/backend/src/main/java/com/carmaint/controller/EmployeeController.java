package com.carmaint.controller;

import cn.hutool.crypto.digest.MD5;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carmaint.common.PageQuery;
import com.carmaint.common.Result;
import com.carmaint.entity.Employee;
import com.carmaint.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "员工管理")
@RestController
@RequestMapping("/api/employee")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @Operation(summary = "分页查询员工")
    @GetMapping("/page")
    public Result<List<Employee>> page(PageQuery pageQuery,
                                         @RequestParam(required = false) String empName,
                                         @RequestParam(required = false) String role,
                                         @RequestParam(required = false) Integer status) {
        Page<Employee> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(empName), Employee::getEmpName, empName)
                .eq(StringUtils.hasText(role), Employee::getRole, role)
                .eq(status != null, Employee::getStatus, status)
                .orderByDesc(Employee::getCreateTime);
        Page<Employee> result = employeeService.page(page, wrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @Operation(summary = "查询所有启用员工")
    @GetMapping("/list")
    public Result<List<Employee>> list() {
        List<Employee> list = employeeService.list(
                new LambdaQueryWrapper<Employee>()
                        .eq(Employee::getStatus, 1)
                        .orderByAsc(Employee::getEmpNo)
        );
        return Result.success(list);
    }

    @Operation(summary = "根据ID查询员工")
    @GetMapping("/{id}")
    public Result<Employee> getById(@PathVariable Long id) {
        Employee employee = employeeService.getById(id);
        employee.setPassword(null);
        return Result.success(employee);
    }

    @Operation(summary = "新增员工")
    @PostMapping
    public Result<Void> save(@RequestBody Employee employee) {
        employee.setPassword(MD5.create().digestHex(employee.getPassword()));
        employeeService.save(employee);
        return Result.success();
    }

    @Operation(summary = "更新员工")
    @PutMapping
    public Result<Void> update(@RequestBody Employee employee) {
        if (StringUtils.hasText(employee.getPassword())) {
            employee.setPassword(MD5.create().digestHex(employee.getPassword()));
        }
        employeeService.updateById(employee);
        return Result.success();
    }

    @Operation(summary = "重置密码")
    @PutMapping("/resetPassword/{id}")
    public Result<Void> resetPassword(@PathVariable Long id) {
        Employee employee = new Employee();
        employee.setId(id);
        employee.setPassword(MD5.create().digestHex("123456"));
        employeeService.updateById(employee);
        return Result.success();
    }

    @Operation(summary = "删除员工")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        employeeService.removeById(id);
        return Result.success();
    }
}
