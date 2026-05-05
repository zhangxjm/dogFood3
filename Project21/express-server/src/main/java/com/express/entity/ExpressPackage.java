package com.express.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("express_package")
public class ExpressPackage {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String trackingNumber;
    
    private String pickupCode;
    
    private String senderName;
    
    private String senderPhone;
    
    private String senderAddress;
    
    private String receiverName;
    
    private String receiverPhone;
    
    private String receiverAddress;
    
    private String expressCompany;
    
    private String packageType;
    
    private Double weight;
    
    private Double freight;
    
    private Integer status;
    
    private LocalDateTime inTime;
    
    private LocalDateTime outTime;
    
    private LocalDateTime expireTime;
    
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
    
    public static final int STATUS_PENDING = 0;
    public static final int STATUS_IN_STORAGE = 1;
    public static final int STATUS_PICKED = 2;
    public static final int STATUS_EXPIRED = 3;
    public static final int STATUS_RETURNED = 4;
}
