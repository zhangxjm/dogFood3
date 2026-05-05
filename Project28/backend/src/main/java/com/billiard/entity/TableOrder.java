package com.billiard.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("table_order")
public class TableOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long tableId;
    private Long memberId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long duration;
    private BigDecimal hourlyRate;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal actualAmount;
    private String paymentMethod;
    private Integer status;
    private Long operatorId;
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
