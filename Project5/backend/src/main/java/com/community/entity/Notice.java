package com.community.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("community_notice")
public class Notice extends BaseEntity {
    private String title;
    private String content;
    private String noticeType;
    private String coverImage;
    private Long publisherId;
    private String publisherName;
    private LocalDateTime publishTime;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer isTop;
    private Integer status;
    private Integer viewCount;
}
