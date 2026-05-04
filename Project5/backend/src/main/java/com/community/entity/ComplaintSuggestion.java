package com.community.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("complaint_suggestion")
public class ComplaintSuggestion extends BaseEntity {
    private Long userId;
    private String userName;
    private String phone;
    private String type;
    private String title;
    private String content;
    private String images;
    private Integer anonymous;
    private String status;
    private Long handlerId;
    private String handlerName;
    private String replyContent;
    private LocalDateTime replyTime;
    private Integer isSatisfied;
    private String satisfactionFeedback;
}
