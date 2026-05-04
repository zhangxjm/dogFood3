package com.carmaint.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stock_record")
public class StockRecord extends BaseEntity {

    private Long partsId;
    private String partsName;
    private String recordType;
    private Integer quantity;
    private Integer beforeQuantity;
    private Integer afterQuantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private Long orderId;
    private String supplier;
    private String remark;
    private Long operEmpId;
    private String operEmpName;
    private LocalDateTime createTime;
}
