package com.driving.school.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("schedule")
public class Schedule {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long coachId;
    private Long vehicleId;
    private Long slotId;
    private LocalDate scheduleDate;
    private Integer maxStudents;
    private Integer currentStudents;
    private Integer status;
    
    @TableField(exist = false)
    private String coachName;
    
    @TableField(exist = false)
    private String vehiclePlate;
    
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
