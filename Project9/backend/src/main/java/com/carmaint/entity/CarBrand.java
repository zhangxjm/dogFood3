package com.carmaint.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("car_brand")
public class CarBrand extends BaseEntity {

    private String brandName;
    private String brandLogo;
    private Integer sortOrder;
    private Integer status;
}
