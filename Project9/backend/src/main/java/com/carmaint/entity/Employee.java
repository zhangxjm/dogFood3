package com.carmaint.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("employee")
public class Employee extends BaseEntity {

    private String empNo;
    private String empName;
    private String phone;
    private String position;
    private String department;
    private String username;
    private String password;
    private String role;
    private Integer status;
}
