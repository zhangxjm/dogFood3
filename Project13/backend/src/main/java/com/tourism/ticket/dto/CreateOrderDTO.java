package com.tourism.ticket.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateOrderDTO {
    @NotNull(message = "景点ID不能为空")
    private Long attractionId;
    @NotNull(message = "门票类型ID不能为空")
    private Long ticketTypeId;
    @NotNull(message = "游玩日期不能为空")
    private LocalDate visitDate;
    @NotNull(message = "购买数量不能为空")
    private Integer quantity;
    private String visitorName;
    private String visitorPhone;
    private String visitorIdCard;
}