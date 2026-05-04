package com.carmaint.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("car_owner")
public class CarOwner extends BaseEntity {

    private String ownerName;
    private String phone;
    private String idCard;
    private String address;
    private String remark;
}
