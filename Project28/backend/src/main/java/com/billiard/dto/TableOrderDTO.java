package com.billiard.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class TableOrderDTO {
    @NotNull(message = "球桌ID不能为空")
    private Long tableId;
    private Long memberId;
    private String memberPhone;
    private String paymentMethod;
    private BigDecimal payAmount;
    private String remark;
}
