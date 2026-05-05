package com.coffeeshop.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderDTO {
    private Long memberId;
    private String remark;
    private List<OrderItemDTO> items;
    private String paymentMethod;
    private BigDecimal receivedAmount;
    private Boolean usePoints;
}