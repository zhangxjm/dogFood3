package com.driving.school.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("student_attendance")
public class StudentAttendance extends BaseEntity {

    private Long practiceReservationId;

    private Long studentId;

    private Long coachId;

    private LocalDate practiceDate;

    private LocalDateTime checkInTime;

    private LocalDateTime checkOutTime;

    private Integer status;

    private String remark;
}
