package com.billiard.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderSettlementDTO {
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    private String paymentMethod;
    private Long memberId;
    private BigDecimal payAmount;
    private String remark;
}
