package com.driving.school.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("student")
public class Student extends BaseEntity {

    private String studentCode;

    private String studentName;

    private Integer gender;

    private LocalDate birthday;

    private String idCard;

    private String phone;

    private String email;

    private String address;

    private Long vehicleTypeId;

    private Long coachId;

    private LocalDate enrollDate;

    private Integer currentStage;

    private Integer status;
}
