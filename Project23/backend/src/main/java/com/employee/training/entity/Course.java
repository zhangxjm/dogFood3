package com.employee.training.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("course")
public class Course implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String courseName;

    private Long categoryId;

    private String description;

    private String coverImage;

    private String videoUrl;

    private String documentUrl;

    private Integer duration;

    private Integer viewCount;

    private Integer sortOrder;

    private Integer status;

    @TableLogic
    private Integer deleted;

    private Long createUserId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String categoryName;

    @TableField(exist = false)
    private Integer progress;
}
