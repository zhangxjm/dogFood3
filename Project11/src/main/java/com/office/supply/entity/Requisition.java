package com.office.supply.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("requisition")
public class Requisition {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String requisitionNo;
    private Long userId;
    private Long deptId;
    private Integer totalQuantity;
    private Integer status;
    private LocalDateTime applyTime;
    private LocalDateTime approveTime;
    private Long approveBy;
    private String approveRemark;
    private LocalDateTime receiveTime;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}