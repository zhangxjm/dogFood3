package com.tourism.ticket.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("daily_quota")
public class DailyQuota {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long attractionId;
    private LocalDate date;
    private Integer totalQuota;
    private Integer usedQuota;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}