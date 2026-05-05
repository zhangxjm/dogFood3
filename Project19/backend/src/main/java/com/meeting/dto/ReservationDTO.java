package com.meeting.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 预约请求DTO
 * 
 * @author Meeting Room System
 */
@Data
public class ReservationDTO {

    /**
     * 会议室ID
     */
    @NotNull(message = "会议室不能为空")
    private Long roomId;

    /**
     * 会议主题
     */
    @NotBlank(message = "会议主题不能为空")
    private String meetingTopic;

    /**
     * 会议描述
     */
    private String meetingDescription;

    /**
     * 参会人数
     */
    private Integer attendeeCount;

    /**
     * 开始时间
     */
    @NotNull(message = "开始时间不能为空")
    @Future(message = "开始时间必须是未来时间")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;
}
