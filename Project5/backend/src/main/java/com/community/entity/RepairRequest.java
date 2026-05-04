package com.community.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("repair_request")
public class RepairRequest extends BaseEntity {
    private Long userId;
    private String userName;
    private String phone;
    private Long buildingId;
    private String roomNo;
    private String repairType;
    private String title;
    private String description;
    private String images;
    private String urgencyLevel;
    private LocalDateTime appointmentTime;
    private String status;
    private Long handlerId;
    private String handlerName;
    private String handlerPhone;
    private LocalDateTime handleTime;
    private String handleDescription;
    private String handleImages;
    private BigDecimal cost;
    private Integer rating;
    private String comment;
}
