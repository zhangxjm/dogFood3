package com.meeting.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 预约实体类
 * 
 * @author Meeting Room System
 */
@Data
@TableName("meeting_reservation")
public class MeetingReservation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 预约ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 预约用户ID
     */
    private Long userId;

    /**
     * 会议室ID
     */
    private Long roomId;

    /**
     * 会议主题
     */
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
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 审批状态: 0-待审批, 1-已通过, 2-已拒绝, 3-已取消
     */
    private Integer approvalStatus;

    /**
     * 审批人ID
     */
    private Long approverId;

    /**
     * 审批意见
     */
    private String approvalComment;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除
     */
    @TableLogic
    private Integer deleted;

    /**
     * 预约用户姓名（非数据库字段）
     */
    @TableField(exist = false)
    private String userName;

    /**
     * 会议室名称（非数据库字段）
     */
    @TableField(exist = false)
    private String roomName;

    /**
     * 审批人姓名（非数据库字段）
     */
    @TableField(exist = false)
    private String approverName;
}
