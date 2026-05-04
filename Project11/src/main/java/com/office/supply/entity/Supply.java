package com.office.supply.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("supply")
public class Supply {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String supplyName;
    private String supplyCode;
    private Long categoryId;
    private String specification;
    private String unit;
    private Integer minStock;
    private Integer maxStock;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}