package com.carmaint.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("parts")
public class Parts extends BaseEntity {

    private Long categoryId;
    private String partsCode;
    private String partsName;
    private String specification;
    private String unit;
    private Integer stockQuantity;
    private Integer minStock;
    private Integer maxStock;
    private BigDecimal salePrice;
    private BigDecimal costPrice;
    private String supplier;
    private String remark;
    private Integer status;
}
