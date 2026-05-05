package com.employee.training.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("exam_record")
public class ExamRecord implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long paperId;

    private String paperName;

    private LocalDateTime startTime;

    private LocalDateTime submitTime;

    private Integer duration;

    private BigDecimal totalScore;

    private BigDecimal passScore;

    private Integer isPassed;

    private String status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String realName;

    @TableField(exist = false)
    private String username;

    @TableField(exist = false)
    private ExamPaper examPaper;

    @TableField(exist = false)
    private List<UserAnswer> userAnswers;

    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_SUBMITTED = "SUBMITTED";
    public static final String STATUS_GRADED = "GRADED";
}
