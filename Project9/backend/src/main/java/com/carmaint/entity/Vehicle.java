package com.carmaint.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("vehicle")
public class Vehicle extends BaseEntity {

    private Long ownerId;
    private Long brandId;
    private Long modelId;
    private String plateNumber;
    private String vin;
    private String engineNumber;
    private LocalDate registerDate;
    private Integer mileage;
    private LocalDate lastMaintainDate;
    private LocalDate nextMaintainDate;
    private Integer nextMaintainMileage;
    private LocalDate insuranceExpireDate;
    private String remark;
}
