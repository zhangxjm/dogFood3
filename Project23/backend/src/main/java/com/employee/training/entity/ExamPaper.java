package com.employee.training.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("exam_paper")
public class ExamPaper implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String paperName;

    private String description;

    private BigDecimal totalScore;

    private BigDecimal passScore;

    private Integer duration;

    private Integer questionCount;

    private Integer status;

    @TableLogic
    private Integer deleted;

    private Long createUserId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private List<QuestionBank> questions;

    @TableField(exist = false)
    private List<ExamPaperQuestion> paperQuestions;

    public static final int STATUS_DRAFT = 0;
    public static final int STATUS_PUBLISHED = 1;
    public static final int STATUS_ARCHIVED = 2;
}
