package com.company.bus.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("bus_fuel_record")
public class BusFuelRecord implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long vehicleId;
    
    private String plateNumber;
    
    private Long usageRecordId;
    
    private String fuelType;
    
    private BigDecimal fuelAmount;
    
    private BigDecimal unitPrice;
    
    private BigDecimal totalAmount;
    
    private Long mileage;
    
    private String fuelStation;
    
    private Long operatorId;
    
    private String operatorName;
    
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
