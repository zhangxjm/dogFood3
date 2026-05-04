package com.music.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("payment")
public class Payment {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long studentId;
    
    private Long courseId;
    
    private Long classId;
    
    private BigDecimal amount;
    
    private BigDecimal paidAmount;
    
    private Integer totalLessons;
    
    private Integer usedLessons;
    
    private Integer remainingLessons;
    
    private String paymentMethod;
    
    private LocalDate paymentDate;
    
    private String status;
    
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
