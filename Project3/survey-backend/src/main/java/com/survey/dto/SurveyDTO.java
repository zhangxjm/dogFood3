package com.survey.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * 问卷创建/更新请求参数
 */
@Data
public class SurveyDTO {

    /**
     * 问卷ID（更新时需要）
     */
    private Long id;

    /**
     * 问卷标题
     */
    @NotBlank(message = "问卷标题不能为空")
    private String title;

    /**
     * 问卷描述
     */
    private String description;

    /**
     * 问题列表
     */
    private List<QuestionDTO> questions;
}

/**
 * 问题DTO
 */
@Data
class QuestionDTO {
    /**
     * 问题ID（更新时需要）
     */
    private Long id;

    /**
     * 问题序号
     */
    private Integer order;

    /**
     * 问题类型：single-单选，multiple-多选，fill-填空
     */
    private String type;

    /**
     * 问题标题
     */
    private String title;

    /**
     * 是否必填
     */
    private Boolean required;

    /**
     * 选项列表（单选/多选时需要）
     */
    private List<OptionDTO> options;
}

/**
 * 选项DTO
 */
@Data
class OptionDTO {
    /**
     * 选项ID（更新时需要）
     */
    private Long id;

    /**
     * 选项标签：A, B, C...
     */
    private String label;

    /**
     * 选项内容
     */
    private String content;
}
