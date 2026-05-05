package com.meeting.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 会议室实体类
 * 
 * @author Meeting Room System
 */
@Data
@TableName("meeting_room")
public class MeetingRoom implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 会议室ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 会议室名称
     */
    private String roomName;

    /**
     * 位置
     */
    private String location;

    /**
     * 容纳人数
     */
    private Integer capacity;

    /**
     * 设备配置
     */
    private String equipment;

    /**
     * 描述
     */
    private String description;

    /**
     * 状态: 1-可用, 0-维护中, 2-禁用
     */
    private Integer status;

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
     * 设备列表（非数据库字段）
     */
    @TableField(exist = false)
    private String[] equipmentList;

    public String[] getEquipmentList() {
        if (this.equipment != null && !this.equipment.isEmpty()) {
            return this.equipment.split(",");
        }
        return new String[0];
    }
}
