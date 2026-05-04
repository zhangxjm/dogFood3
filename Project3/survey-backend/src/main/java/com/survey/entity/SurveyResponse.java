package com.survey.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 问卷回答实体类
 */
@Data
@TableName("survey_response")
public class SurveyResponse {

    /**
     * 回答ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 问卷ID
     */
    private Long surveyId;

    /**
     * 回答者用户ID（未登录用户为null）
     */
    private Long userId;

    /**
     * 回答者名称（未登录用户可为空或匿名）
     */
    private String respondentName;

    /**
     * 回答内容JSON（题号到答案的映射）
     */
    private String answers;

    /**
     * 回答时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标识：0-未删除，1-已删除
     */
    @TableLogic
    private Integer deleted;
}
