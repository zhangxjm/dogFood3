package com.office.supply.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("requisition_item")
public class RequisitionItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long requisitionId;
    private Long supplyId;
    private Integer quantity;
    private Integer approvedQuantity;
    private Integer receiveQuantity;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}