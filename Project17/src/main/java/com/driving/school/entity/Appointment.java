package com.driving.school.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("appointment")
public class Appointment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studentId;
    private Long scheduleId;
    private LocalDateTime appointmentTime;
    private Integer status;
    private LocalDateTime cancelTime;
    private String cancelReason;
    
    @TableField(exist = false)
    private String studentName;
    
    @TableField(exist = false)
    private String coachName;
    
    @TableField(exist = false)
    private String vehiclePlate;
    
    @TableField(exist = false)
    private String scheduleDate;
    
    @TableField(exist = false)
    private String slotName;
    
    @TableField(exist = false)
    private String startTime;
    
    @TableField(exist = false)
    private String endTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
