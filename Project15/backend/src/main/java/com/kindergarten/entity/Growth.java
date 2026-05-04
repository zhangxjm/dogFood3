package com.kindergarten.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("growth")
public class Growth {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long childId;
    private String childName;
    private String title;
    private String content;
    private String images;
    private Integer type;
    private Long teacherId;
    private String teacherName;
    private Integer likeCount;
    private Integer commentCount;
    private Integer status;
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}