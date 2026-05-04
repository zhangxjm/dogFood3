package com.driving.school.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("payment_record")
public class PaymentRecord extends BaseEntity {

    private Long studentId;

    private String paymentNo;

    private String paymentType;

    private BigDecimal amount;

    private String paymentMethod;

    private LocalDate paymentDate;

    private String remark;

    private Long operatorId;
}
