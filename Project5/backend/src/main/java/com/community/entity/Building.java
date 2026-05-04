package com.community.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("community_building")
public class Building extends BaseEntity {
    private String buildingName;
    private String buildingNo;
    private Integer floors;
    private Integer units;
    private Integer roomsPerFloor;
    private String description;
}
