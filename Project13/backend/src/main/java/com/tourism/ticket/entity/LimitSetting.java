package com.tourism.ticket.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("limit_setting")
public class LimitSetting {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long attractionId;
    private Integer dailyQuota;
    private Integer maxPerOrder;
    private Integer advanceBookingDays;
    private Integer cancelHours;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}