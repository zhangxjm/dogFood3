package com.carmaint.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("repair_order")
public class RepairOrder extends BaseEntity {

    private String orderNo;
    private Long vehicleId;
    private Long ownerId;
    private LocalDateTime arriveTime;
    private String orderType;
    private String status;
    private Integer mileage;
    private String fuelLevel;
    private String faultDescription;
    private String customerRequest;
    private Long assignEmpId;
    private LocalDateTime assignTime;
    private LocalDateTime completeTime;
    private LocalDateTime settleTime;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal actualAmount;
    private String paymentMethod;
    private String remark;
}
