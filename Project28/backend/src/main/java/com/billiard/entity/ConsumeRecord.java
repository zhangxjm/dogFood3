package com.billiard.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("consume_record")
public class ConsumeRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String recordNo;
    private Long orderId;
    private Long memberId;
    private Long tableId;
    private String consumeType;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long duration;
    private BigDecimal unitPrice;
    private BigDecimal amount;
    private BigDecimal discount;
    private BigDecimal actualAmount;
    private String paymentMethod;
    private Long operatorId;
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
