package com.billiard.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("member_recharge")
public class MemberRecharge {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String rechargeNo;
    private Long memberId;
    private BigDecimal rechargeAmount;
    private BigDecimal giftAmount;
    private BigDecimal totalAmount;
    private String paymentMethod;
    private Long operatorId;
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
