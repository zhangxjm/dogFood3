package com.survey.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 问卷实体类
 */
@Data
@TableName("survey")
public class Survey {

    /**
     * 问卷ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 问卷标题
     */
    private String title;

    /**
     * 问卷描述
     */
    private String description;

    /**
     * 创建者ID
     */
    private Long creatorId;

    /**
     * 创建者名称
     */
    private String creatorName;

    /**
     * 状态：draft-草稿，published-已发布，closed-已关闭
     */
    private String status;

    /**
     * 问卷问题JSON（包含所有题目配置）
     */
    private String questions;

    /**
     * 访问次数
     */
    private Integer visitCount;

    /**
     * 回答次数
     */
    private Integer answerCount;

    /**
     * 创建时间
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
