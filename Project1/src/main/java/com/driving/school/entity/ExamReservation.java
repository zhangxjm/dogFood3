package com.driving.school.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exam_reservation")
public class ExamReservation extends BaseEntity {

    private Long studentId;

    private Long examScheduleId;

    private Integer examType;

    private LocalDate reservationDate;

    private Integer status;

    private Integer examResult;

    private Integer score;

    private String remark;
}
