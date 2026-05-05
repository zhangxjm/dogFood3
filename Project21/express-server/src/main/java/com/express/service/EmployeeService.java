package com.express.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.express.entity.Employee;
import com.express.mapper.EmployeeMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

@Service
public class EmployeeService extends ServiceImpl<EmployeeMapper, Employee> {
    
    public Employee login(String username, String password) {
        String encryptedPassword = DigestUtils.md5DigestAsHex(password.getBytes());
        return this.lambdaQuery()
                .eq(Employee::getUsername, username)
                .eq(Employee::getPassword, encryptedPassword)
                .eq(Employee::getStatus, Employee.STATUS_ACTIVE)
                .one();
    }
    
    public Page<Employee> pageQuery(Integer pageNum, Integer pageSize, String keyword) {
        Page<Employee> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(Employee::getUsername, keyword)
                    .or().like(Employee::getName, keyword)
                    .or().like(Employee::getPhone, keyword)
            );
        }
        wrapper.orderByDesc(Employee::getCreateTime);
        
        return this.page(page, wrapper);
    }
    
    public boolean createEmployee(Employee employee) {
        employee.setPassword(DigestUtils.md5DigestAsHex(employee.getPassword().getBytes()));
        employee.setStatus(Employee.STATUS_ACTIVE);
        return this.save(employee);
    }
    
    public boolean resetPassword(Long id, String newPassword) {
        Employee employee = this.getById(id);
        if (employee != null) {
            employee.setPassword(DigestUtils.md5DigestAsHex(newPassword.getBytes()));
            return this.updateById(employee);
        }
        return false;
    }
}
