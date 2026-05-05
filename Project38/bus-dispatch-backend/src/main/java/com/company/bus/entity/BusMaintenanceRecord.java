package com.company.bus.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("bus_maintenance_record")
public class BusMaintenanceRecord implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long vehicleId;
    
    private String plateNumber;
    
    private Integer maintenanceType;
    
    private LocalDate maintenanceDate;
    
    private Long mileage;
    
    private BigDecimal cost;
    
    private String maintenanceUnit;
    
    private String content;
    
    private String parts;
    
    private Long operatorId;
    
    private String operatorName;
    
    private LocalDate nextMaintenanceDate;
    
    private Long nextMaintenanceMileage;
    
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
