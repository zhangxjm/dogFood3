package com.meeting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.meeting.entity.MeetingReservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约Mapper接口
 * 
 * @author Meeting Room System
 */
@Mapper
public interface MeetingReservationMapper extends BaseMapper<MeetingReservation> {

    /**
     * 检查时间冲突
     * 查询指定会议室在指定时间范围内是否有已通过的预约
     * 时间冲突逻辑：(startTime < end) AND (endTime > start)
     */
    @Select("SELECT COUNT(*) FROM meeting_reservation " +
            "WHERE room_id = #{roomId} " +
            "AND approval_status = 1 " +
            "AND deleted = 0 " +
            "AND (#{startTime} < end_time) AND (#{endTime} > start_time) " +
            "AND id != IFNULL(#{excludeId}, 0)")
    int countConflictingReservations(
            @Param("roomId") Long roomId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("excludeId") Long excludeId);

    /**
     * 查询用户的预约列表（带用户名和会议室名）
     */
    @Select("SELECT mr.*, u.real_name as user_name, mr.room_name as room_name, ar.real_name as approver_name " +
            "FROM meeting_reservation mr " +
            "LEFT JOIN sys_user u ON mr.user_id = u.id " +
            "LEFT JOIN meeting_room r ON mr.room_id = r.id " +
            "LEFT JOIN sys_user ar ON mr.approver_id = ar.id " +
            "WHERE mr.deleted = 0 " +
            "AND mr.user_id = #{userId} " +
            "ORDER BY mr.create_time DESC")
    List<MeetingReservation> selectByUserIdWithDetails(@Param("userId") Long userId);

    /**
     * 查询所有预约列表（带用户名和会议室名）
     */
    @Select("SELECT mr.*, u.real_name as user_name, r.room_name as room_name, ar.real_name as approver_name " +
            "FROM meeting_reservation mr " +
            "LEFT JOIN sys_user u ON mr.user_id = u.id " +
            "LEFT JOIN meeting_room r ON mr.room_id = r.id " +
            "LEFT JOIN sys_user ar ON mr.approver_id = ar.id " +
            "WHERE mr.deleted = 0 " +
            "ORDER BY mr.create_time DESC")
    List<MeetingReservation> selectAllWithDetails();

    /**
     * 根据ID查询预约详情（带用户名和会议室名）
     */
    @Select("SELECT mr.*, u.real_name as user_name, r.room_name as room_name, ar.real_name as approver_name " +
            "FROM meeting_reservation mr " +
            "LEFT JOIN sys_user u ON mr.user_id = u.id " +
            "LEFT JOIN meeting_room r ON mr.room_id = r.id " +
            "LEFT JOIN sys_user ar ON mr.approver_id = ar.id " +
            "WHERE mr.id = #{id} AND mr.deleted = 0")
    MeetingReservation selectByIdWithDetails(@Param("id") Long id);

    /**
     * 统计指定日期的预约数量
     */
    @Select("SELECT COUNT(*) FROM meeting_reservation " +
            "WHERE DATE(start_time) = DATE(#{date}) " +
            "AND approval_status = 1 " +
            "AND deleted = 0")
    int countByDate(@Param("date") LocalDateTime date);

    /**
     * 统计指定会议室的预约数量
     */
    @Select("SELECT COUNT(*) FROM meeting_reservation " +
            "WHERE room_id = #{roomId} " +
            "AND approval_status = 1 " +
            "AND deleted = 0")
    int countByRoomId(@Param("roomId") Long roomId);
}
