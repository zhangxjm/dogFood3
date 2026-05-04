package com.kindergarten.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("leave_record")
public class Leave {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long childId;
    private String childName;
    private Long parentId;
    private String parentName;
    private Long classId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer days;
    private String reason;
    private String images;
    private Integer status;
    private Long approverId;
    private String approverName;
    private String approveRemark;
    private LocalDateTime approveTime;
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}