package com.tourism.ticket.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ticket_type")
public class TicketType {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long attractionId;
    private String typeName;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String description;
    private Integer validDays;
    private Integer status;
    private Integer sort;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}