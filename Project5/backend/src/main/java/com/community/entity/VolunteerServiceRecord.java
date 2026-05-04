package com.community.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("volunteer_service_record")
public class VolunteerServiceRecord extends BaseEntity {
    private Long volunteerId;
    private Long activityId;
    private String activityName;
    private String serviceContent;
    private LocalDate serviceDate;
    private Integer serviceHours;
    private String serviceLocation;
    private Integer participants;
    private String description;
    private String images;
    private Integer rating;
    private String feedback;
    private Integer status;
    private Long confirmUserId;
    private LocalDateTime confirmTime;
}
