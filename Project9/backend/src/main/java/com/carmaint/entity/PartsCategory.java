package com.carmaint.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("parts_category")
public class PartsCategory extends BaseEntity {

    private String categoryName;
    private Long parentId;
    private Integer sortOrder;
    private Integer status;
}
