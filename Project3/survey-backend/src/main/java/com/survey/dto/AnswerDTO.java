package com.survey.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 提交问卷回答请求参数
 */
@Data
public class AnswerDTO {

    /**
     * 问卷ID
     */
    @NotNull(message = "问卷ID不能为空")
    private Long surveyId;

    /**
     * 回答者名称（可选）
     */
    private String respondentName;

    /**
     * 回答内容：key为问题序号，value为答案
     * 单选："A"
     * 多选：["A", "B"]
     * 填空："回答内容"
     */
    private Map<Integer, Object> answers;
}
