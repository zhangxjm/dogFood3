package com.meeting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.meeting.common.PageResult;
import com.meeting.dto.ApprovalDTO;
import com.meeting.dto.ReservationDTO;
import com.meeting.entity.MeetingRoom;
import com.meeting.entity.MeetingReservation;
import com.meeting.entity.User;
import com.meeting.exception.BusinessException;
import com.meeting.mapper.MeetingRoomMapper;
import com.meeting.mapper.MeetingReservationMapper;
import com.meeting.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 预约服务
 * 
 * @author Meeting Room System
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MeetingReservationService {

    private final MeetingReservationMapper reservationMapper;
    private final MeetingRoomMapper roomMapper;
    private final UserMapper userMapper;
    private final AuthService authService;

    /**
     * 分页查询预约列表
     */
    public PageResult<MeetingReservation> list(Integer pageNum, Integer pageSize, Long roomId, 
                                                 Integer approvalStatus, String keyword) {
        Long userId = authService.getCurrentUserId();
        boolean isAdmin = authService.isAdmin();
        
        List<MeetingReservation> allReservations;
        if (isAdmin) {
            allReservations = reservationMapper.selectAllWithDetails();
        } else {
            allReservations = reservationMapper.selectByUserIdWithDetails(userId);
        }
        
        List<MeetingReservation> filtered = allReservations.stream()
                .filter(r -> roomId == null || r.getRoomId().equals(roomId))
                .filter(r -> approvalStatus == null || r.getApprovalStatus().equals(approvalStatus))
                .filter(r -> keyword == null || keyword.isEmpty() || 
                        (r.getMeetingTopic() != null && r.getMeetingTopic().contains(keyword)) ||
                        (r.getRoomName() != null && r.getRoomName().contains(keyword)))
                .toList();
        
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, filtered.size());
        List<MeetingReservation> records = filtered.subList(start, end);
        
        return new PageResult<>(records, (long) filtered.size(), (long) pageNum, (long) pageSize);
    }

    /**
     * 获取预约详情
     */
    public MeetingReservation getById(Long id) {
        MeetingReservation reservation = reservationMapper.selectByIdWithDetails(id);
        if (reservation == null) {
            throw new BusinessException("预约记录不存在");
        }
        
        Long userId = authService.getCurrentUserId();
        boolean isAdmin = authService.isAdmin();
        if (!isAdmin && !reservation.getUserId().equals(userId)) {
            throw new BusinessException("无权查看该预约记录");
        }
        
        return reservation;
    }

    /**
     * 创建预约
     */
    @Transactional
    public void create(ReservationDTO dto) {
        Long userId = authService.getCurrentUserId();
        
        MeetingRoom room = roomMapper.selectById(dto.getRoomId());
        if (room == null || room.getStatus() != 1) {
            throw new BusinessException("会议室不存在或不可用");
        }
        
        if (dto.getEndTime().isBefore(dto.getStartTime()) || dto.getEndTime().isEqual(dto.getStartTime())) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }
        
        if (dto.getAttendeeCount() != null && dto.getAttendeeCount() > room.getCapacity()) {
            throw new BusinessException("参会人数超过会议室容纳人数（最多" + room.getCapacity() + "人）");
        }
        
        int conflictCount = reservationMapper.countConflictingReservations(
                dto.getRoomId(), dto.getStartTime(), dto.getEndTime(), null);
        if (conflictCount > 0) {
            throw new BusinessException("该时间段会议室已被预约，请选择其他时间");
        }
        
        MeetingReservation reservation = new MeetingReservation();
        reservation.setUserId(userId);
        reservation.setRoomId(dto.getRoomId());
        reservation.setMeetingTopic(dto.getMeetingTopic());
        reservation.setMeetingDescription(dto.getMeetingDescription());
        reservation.setAttendeeCount(dto.getAttendeeCount());
        reservation.setStartTime(dto.getStartTime());
        reservation.setEndTime(dto.getEndTime());
        reservation.setApprovalStatus(1);
        
        reservationMapper.insert(reservation);
        
        log.info("用户{}创建预约: 会议室{}, 时间{} - {}", 
                userId, dto.getRoomId(), dto.getStartTime(), dto.getEndTime());
    }

    /**
     * 取消预约
     */
    @Transactional
    public void cancel(Long id) {
        MeetingReservation reservation = getById(id);
        
        if (reservation.getApprovalStatus() == 3) {
            throw new BusinessException("预约已取消");
        }
        
        Long userId = authService.getCurrentUserId();
        boolean isAdmin = authService.isAdmin();
        if (!isAdmin && !reservation.getUserId().equals(userId)) {
            throw new BusinessException("无权取消该预约");
        }
        
        if (reservation.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("会议已开始，无法取消");
        }
        
        reservation.setApprovalStatus(3);
        reservationMapper.updateById(reservation);
        
        log.info("取消预约: {}", id);
    }

    /**
     * 审批预约
     */
    @Transactional
    public void approve(ApprovalDTO dto) {
        if (!authService.hasApprovalPermission()) {
            throw new BusinessException("无权审批预约");
        }
        
        MeetingReservation reservation = reservationMapper.selectById(dto.getReservationId());
        if (reservation == null) {
            throw new BusinessException("预约记录不存在");
        }
        
        if (reservation.getApprovalStatus() != 0) {
            throw new BusinessException("该预约无需审批");
        }
        
        Long approverId = authService.getCurrentUserId();
        
        reservation.setApprovalStatus(dto.getApprovalStatus());
        reservation.setApproverId(approverId);
        reservation.setApprovalComment(dto.getApprovalComment());
        reservation.setApprovalTime(LocalDateTime.now());
        
        reservationMapper.updateById(reservation);
        
        log.info("审批预约: {}, 状态: {}", dto.getReservationId(), dto.getApprovalStatus());
    }

    /**
     * 检查时间冲突
     */
    public Map<String, Object> checkConflict(Long roomId, LocalDateTime startTime, LocalDateTime endTime, Long excludeId) {
        Map<String, Object> result = new HashMap<>();
        
        if (endTime.isBefore(startTime) || endTime.isEqual(startTime)) {
            result.put("hasConflict", true);
            result.put("message", "结束时间必须晚于开始时间");
            return result;
        }
        
        int conflictCount = reservationMapper.countConflictingReservations(roomId, startTime, endTime, excludeId);
        
        result.put("hasConflict", conflictCount > 0);
        if (conflictCount > 0) {
            result.put("message", "该时间段会议室已被预约，请选择其他时间");
        } else {
            result.put("message", "该时间段可用");
        }
        
        return result;
    }

    /**
     * 获取预约统计
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        LambdaQueryWrapper<MeetingReservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MeetingReservation::getDeleted, 0);
        Long total = reservationMapper.selectCount(wrapper);
        
        wrapper.clear();
        wrapper.eq(MeetingReservation::getApprovalStatus, 1)
               .eq(MeetingReservation::getDeleted, 0);
        Long approved = reservationMapper.selectCount(wrapper);
        
        wrapper.clear();
        wrapper.eq(MeetingReservation::getApprovalStatus, 0)
               .eq(MeetingReservation::getDeleted, 0);
        Long pending = reservationMapper.selectCount(wrapper);
        
        wrapper.clear();
        wrapper.eq(MeetingReservation::getApprovalStatus, 3)
               .eq(MeetingReservation::getDeleted, 0);
        Long cancelled = reservationMapper.selectCount(wrapper);
        
        stats.put("total", total);
        stats.put("approved", approved);
        stats.put("pending", pending);
        stats.put("cancelled", cancelled);
        
        return stats;
    }

    /**
     * 获取用户的预约历史
     */
    public List<MeetingReservation> getMyHistory() {
        Long userId = authService.getCurrentUserId();
        return reservationMapper.selectByUserIdWithDetails(userId);
    }
}
