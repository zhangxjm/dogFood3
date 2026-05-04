package com.community.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("activity_registration")
public class ActivityRegistration extends BaseEntity {
    private Long activityId;
    private Long userId;
    private String userName;
    private String phone;
    private Integer numberOfPeople;
    private LocalDateTime registrationTime;
    private Integer status;
    private LocalDateTime checkInTime;
}
