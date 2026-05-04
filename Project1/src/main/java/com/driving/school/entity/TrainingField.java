package com.driving.school.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("training_field")
public class TrainingField extends BaseEntity {

    private String fieldName;

    private String fieldCode;

    private String address;

    private String area;

    private Integer maxCapacity;

    private String description;

    private Integer status;

    private String managerName;

    private String phone;

    private String remark;
}
