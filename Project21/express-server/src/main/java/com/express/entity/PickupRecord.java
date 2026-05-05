package com.express.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("pickup_record")
public class PickupRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long packageId;
    
    private String trackingNumber;
    
    private String pickupCode;
    
    private String receiverName;
    
    private String receiverPhone;
    
    private String pickupPersonName;
    
    private String pickupPersonPhone;
    
    private String idCardNumber;
    
    private LocalDateTime pickupTime;
    
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableLogic
    private Integer deleted;
}
