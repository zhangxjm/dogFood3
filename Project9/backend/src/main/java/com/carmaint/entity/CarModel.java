package com.carmaint.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("car_model")
public class CarModel extends BaseEntity {

    private Long brandId;
    private String modelName;
    private String modelYear;
    private String displacement;
    private String fuelType;
    private Integer sortOrder;
    private Integer status;
}
