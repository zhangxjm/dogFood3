package com.driving.school.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exam_schedule")
public class ExamSchedule extends BaseEntity {

    private Integer examType;

    private LocalDate examDate;

    private String examTime;

    private String location;

    private Integer maxCount;

    private Integer currentCount;

    private Integer status;
}
