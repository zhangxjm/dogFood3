package com.community.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("convenience_info")
public class ConvenienceInfo extends BaseEntity {
    private String title;
    private String content;
    private String infoType;
    private String coverImage;
    private Long publisherId;
    private String publisherName;
    private LocalDateTime publishTime;
    private String source;
    private Integer isTop;
    private Integer status;
    private Integer viewCount;
}
