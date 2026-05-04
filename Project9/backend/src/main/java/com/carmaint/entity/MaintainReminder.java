package com.carmaint.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("maintain_reminder")
public class MaintainReminder extends BaseEntity {

    private Long vehicleId;
    private String reminderType;
    private LocalDate remindDate;
    private Integer remindMileage;
    private Integer currentMileage;
    private Integer status;
    private LocalDateTime remindTime;
    private String remark;
}
