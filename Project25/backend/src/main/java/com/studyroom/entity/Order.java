package com.studyroom.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("orders")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long reservationId;
    
    private Long userId;
    
    private String orderNumber;
    
    private BigDecimal totalAmount;
    
    private String status;
    
    private String paymentMethod;
    
    private LocalDateTime paidAt;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(exist = false)
    private String username;
    
    @TableField(exist = false)
    private String seatNumber;
    
    @TableField(exist = false)
    private String reservationDate;
    
    @TableField(exist = false)
    private String slotName;
}
