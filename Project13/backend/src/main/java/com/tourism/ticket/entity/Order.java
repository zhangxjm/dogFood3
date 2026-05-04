package com.tourism.ticket.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("`order`")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long attractionId;
    private Long ticketTypeId;
    private LocalDate visitDate;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private String visitorName;
    private String visitorPhone;
    private String visitorIdCard;
    private Integer status;
    private String voucherCode;
    private LocalDateTime payTime;
    private LocalDateTime enterTime;
    private LocalDateTime cancelTime;
    private LocalDateTime refundTime;
    private String refundReason;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}