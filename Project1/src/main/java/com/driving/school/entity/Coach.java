package com.driving.school.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("coach")
public class Coach extends BaseEntity {

    private String coachName;

    private String coachCode;

    private Integer gender;

    private String phone;

    private String idCard;

    private String licenseType;

    private String licenseNumber;

    private LocalDate hireDate;

    private Integer status;
}
