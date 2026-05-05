package com.company.bus.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("bus_approval_record")
public class BusApprovalRecord implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long requestId;
    
    private Long approverId;
    
    private String approverName;
    
    private Integer approvalAction;
    
    private String approvalComment;
    
    private LocalDateTime approvalTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
