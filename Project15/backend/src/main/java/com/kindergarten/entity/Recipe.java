package com.kindergarten.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("recipe")
public class Recipe {
    @TableId(type = IdType.AUTO)
    private Long id;
    private LocalDate recipeDate;
    private String breakfast;
    private String breakfastImg;
    private String lunch;
    private String lunchImg;
    private String dinner;
    private String dinnerImg;
    private String snack;
    private String snackImg;
    private String nutrition;
    private Long creatorId;
    private Integer status;
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}