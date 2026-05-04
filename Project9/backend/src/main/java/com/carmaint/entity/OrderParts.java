package com.carmaint.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_parts")
public class OrderParts extends BaseEntity {

    private Long orderId;
    private Long partsId;
    private String partsCode;
    private String partsName;
    private String specification;
    private String unit;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal costPrice;
    private BigDecimal totalPrice;
    private String status;
    private String remark;
}
