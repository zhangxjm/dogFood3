package com.driving.school.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("student_archive")
public class StudentArchive extends BaseEntity {

    private Long studentId;

    private String idCardFront;

    private String idCardBack;

    private String photo;

    private String healthCertificate;

    private String otherDocuments;
}
