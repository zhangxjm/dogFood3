package com.company.bus.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("bus_dispatch_request")
public class BusDispatchRequest implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String requestNo;
    
    private Long applicantId;
    
    private String applicantName;
    
    private String department;
    
    private Long vehicleId;
    
    private String plateNumber;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private String purpose;
    
    private String startPlace;
    
    private String endPlace;
    
    private Integer passengers;
    
    private Integer status;
    
    private Long currentApproverId;
    
    private String rejectReason;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(exist = false)
    private List<BusApprovalRecord> approvalRecords;
}
