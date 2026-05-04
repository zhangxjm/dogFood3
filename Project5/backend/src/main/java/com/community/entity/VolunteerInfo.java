package com.community.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("volunteer_info")
public class VolunteerInfo extends BaseEntity {
    private Long userId;
    private String volunteerName;
    private String phone;
    private String idCard;
    private Integer gender;
    private LocalDate birthDate;
    private String photo;
    private String address;
    private String skills;
    private String serviceAreas;
    private String volunteerCode;
    private Integer totalServiceHours;
    private Integer totalServiceCount;
    private Integer rating;
    private Integer status;
    private LocalDateTime applyTime;
    private LocalDateTime auditTime;
    private Long auditUserId;
    private String auditRemark;
}
