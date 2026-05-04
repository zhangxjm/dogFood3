package com.office.supply.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("inventory_check")
public class InventoryCheck {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String checkNo;
    private Long supplyId;
    private Integer bookQuantity;
    private Integer actualQuantity;
    private Integer diffQuantity;
    private BigDecimal diffAmount;
    private LocalDate checkDate;
    private Long checkBy;
    private String remark;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}