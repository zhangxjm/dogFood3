package com.office.supply.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("inventory")
public class Inventory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long supplyId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalValue;
    private String warehouse;
    private LocalDateTime lastInTime;
    private LocalDateTime lastOutTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}