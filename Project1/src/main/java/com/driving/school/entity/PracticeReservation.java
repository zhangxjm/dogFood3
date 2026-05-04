package com.driving.school.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("practice_reservation")
public class PracticeReservation extends BaseEntity {

    private Long studentId;

    private Long coachId;

    private Long trainingFieldId;

    private Long timeSlotId;

    private LocalDate practiceDate;

    private Integer status;

    private String remark;
}
