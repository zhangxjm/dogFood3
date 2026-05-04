package com.carmaint.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("repair_record")
public class RepairRecord extends BaseEntity {

    private Long orderId;
    private String orderNo;
    private Long vehicleId;
    private String plateNumber;
    private String ownerName;
    private String orderType;
    private LocalDate repairDate;
    private Integer mileage;
    private String repairItems;
    private String partsUsed;
    private BigDecimal totalAmount;
    private BigDecimal actualAmount;
    private String remark;
}
