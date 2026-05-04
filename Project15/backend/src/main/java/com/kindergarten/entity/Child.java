package com.kindergarten.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("child")
public class Child {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String avatar;
    private Integer gender;
    private LocalDate birthday;
    private Long classId;
    private Long parentId;
    private String healthStatus;
    private String allergies;
    private String emergencyContact;
    private String emergencyPhone;
    private String address;
    private String remark;
    private Integer status;
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}