package com.carmaint.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("repair_item")
public class RepairItem extends BaseEntity {

    private String itemName;
    private String itemType;
    private String unit;
    private BigDecimal price;
    private BigDecimal costPrice;
    private String description;
    private Integer sortOrder;
    private Integer status;
}
