package com.community.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("community_activity")
public class Activity extends BaseEntity {
    private String activityName;
    private String activityType;
    private String description;
    private String coverImage;
    private String activityLocation;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime registrationDeadline;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private Long organizerId;
    private String organizerName;
    private String activityStatus;
    private Integer isVolunteer;
    private Integer volunteerHours;
    private Integer status;
    private Integer viewCount;
}
