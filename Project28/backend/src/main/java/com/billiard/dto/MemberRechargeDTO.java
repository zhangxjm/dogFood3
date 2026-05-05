package com.billiard.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class MemberRechargeDTO {
    @NotNull(message = "会员ID不能为空")
    private Long memberId;
    
    @NotNull(message = "充值金额不能为空")
    private BigDecimal rechargeAmount;
    
    private BigDecimal giftAmount;
    private String paymentMethod;
    private String remark;
}
