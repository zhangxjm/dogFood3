package com.carmaint.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.carmaint.entity.Employee;
import com.carmaint.mapper.EmployeeMapper;
import com.carmaint.service.EmployeeService;
import org.springframework.stereotype.Service;

@Service
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements EmployeeService {
}
