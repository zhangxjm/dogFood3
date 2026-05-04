package com.carmaint.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("maintain_package")
public class MaintainPackage extends BaseEntity {

    private String packageName;
    private String packageType;
    private Integer mileageInterval;
    private Integer timeInterval;
    private BigDecimal price;
    private String description;
    private String includeItems;
    private String includeParts;
    private Integer sortOrder;
    private Integer status;
}
