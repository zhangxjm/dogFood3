package com.meeting.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 审批请求DTO
 * 
 * @author Meeting Room System
 */
@Data
public class ApprovalDTO {

    /**
     * 预约ID
     */
    @NotNull(message = "预约ID不能为空")
    private Long reservationId;

    /**
     * 审批状态: 1-通过, 2-拒绝
     */
    @NotNull(message = "审批状态不能为空")
    private Integer approvalStatus;

    /**
     * 审批意见
     */
    private String approvalComment;
}
