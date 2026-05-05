package com.company.bus.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("bus_vehicle")
public class BusVehicle implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String plateNumber;
    
    private String vehicleType;
    
    private String vehicleModel;
    
    private String brand;
    
    private String color;
    
    private LocalDate buyDate;
    
    private Long mileage;
    
    private BigDecimal fuelCapacity;
    
    private Integer status;
    
    private String imageUrl;
    
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
