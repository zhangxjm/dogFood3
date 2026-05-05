package com.employee.training.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("user_course")
public class UserCourse implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long courseId;

    private Integer progress;

    private Integer learnDuration;

    private Integer isCompleted;

    private LocalDateTime lastLearnTime;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String courseName;

    @TableField(exist = false)
    private String coverImage;

    @TableField(exist = false)
    private Integer courseDuration;
}
