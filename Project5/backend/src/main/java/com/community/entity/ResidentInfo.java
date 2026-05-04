package com.community.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("resident_info")
public class ResidentInfo extends BaseEntity {
    private Long buildingId;
    private String unitNo;
    private String roomNo;
    private String residentName;
    private String phone;
    private String idCard;
    private Integer gender;
    private LocalDate birthDate;
    private String householdType;
    private LocalDate checkInDate;
    private Integer familyMembers;
    private String emergencyContact;
    private String emergencyPhone;
    private String remarks;
    private Integer status;
}
