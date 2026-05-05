package com.calligraphy.training.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("hour_deduction")
public class HourDeduction implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentCourseId;

    private Long studentId;

    private Long courseId;

    private Long attendanceId;

    private Integer hours;

    private Integer beforeHours;

    private Integer afterHours;

    private String reason;

    private Long operatorId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}