package com.driving.school.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("practice_time_slot")
public class PracticeTimeSlot extends BaseEntity {

    private String timeSlot;

    private LocalTime startTime;

    private LocalTime endTime;

    private Integer status;
}
