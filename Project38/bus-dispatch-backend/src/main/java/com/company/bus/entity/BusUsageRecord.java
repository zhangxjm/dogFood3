package com.company.bus.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("bus_usage_record")
public class BusUsageRecord implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long requestId;
    
    private Long vehicleId;
    
    private String plateNumber;
    
    private Long driverId;
    
    private String driverName;
    
    private Long startMileage;
    
    private Long endMileage;
    
    private LocalDateTime actualStartTime;
    
    private LocalDateTime actualEndTime;
    
    private String purpose;
    
    private String startPlace;
    
    private String endPlace;
    
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
