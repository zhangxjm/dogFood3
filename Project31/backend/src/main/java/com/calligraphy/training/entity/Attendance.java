package com.calligraphy.training.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Data
@TableName("attendance")
public class Attendance implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentCourseId;

    private Long studentId;

    private Long courseId;

    private Long scheduleId;

    private Long teacherId;

    private LocalDate attendanceDate;

    private LocalTime startTime;

    private LocalTime endTime;

    private Integer hours;

    private Integer status;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}