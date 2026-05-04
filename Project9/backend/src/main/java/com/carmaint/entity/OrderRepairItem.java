package com.carmaint.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_repair_item")
public class OrderRepairItem extends BaseEntity {

    private Long orderId;
    private Long repairItemId;
    private String itemName;
    private String unit;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private BigDecimal workHours;
    private BigDecimal workHourFee;
    private Long empId;
    private String status;
    private String remark;
}
