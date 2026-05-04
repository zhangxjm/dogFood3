package com.community.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("neighborhood_help")
public class NeighborhoodHelp extends BaseEntity {
    private Long userId;
    private String userName;
    private String phone;
    private String title;
    private String content;
    private String helpType;
    private String images;
    private String location;
    private String reward;
    private LocalDateTime deadline;
    private String contactWay;
    private String status;
    private Long helperId;
    private String helperName;
    private String helperPhone;
    private LocalDateTime acceptTime;
    private LocalDateTime completeTime;
    private Integer rating;
    private String comment;
    private Integer viewCount;
}
