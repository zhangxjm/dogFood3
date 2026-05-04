package com.driving.school.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("vehicle_type")
public class VehicleType extends BaseEntity {

    private String typeName;

    private String typeCode;

    private String description;

    private Integer status;
}
