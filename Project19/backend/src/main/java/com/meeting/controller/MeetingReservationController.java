package com.meeting.controller;

import com.meeting.common.PageResult;
import com.meeting.common.Result;
import com.meeting.dto.ApprovalDTO;
import com.meeting.dto.ReservationDTO;
import com.meeting.entity.MeetingReservation;
import com.meeting.service.MeetingReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 预约控制器
 * 
 * @author Meeting Room System
 */
@Tag(name = "预约管理", description = "会议室预约、审批、查询")
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class MeetingReservationController {

    private final MeetingReservationService reservationService;

    /**
     * 分页查询预约列表
     */
    @Operation(summary = "分页查询预约列表")
    @GetMapping
    public Result<PageResult<MeetingReservation>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) Integer approvalStatus,
            @RequestParam(required = false) String keyword) {
        PageResult<MeetingReservation> result = reservationService.list(pageNum, pageSize, roomId, approvalStatus, keyword);
        return Result.success(result);
    }

    /**
     * 获取预约详情
     */
    @Operation(summary = "获取预约详情")
    @GetMapping("/{id}")
    public Result<MeetingReservation> getById(@PathVariable Long id) {
        MeetingReservation reservation = reservationService.getById(id);
        return Result.success(reservation);
    }

    /**
     * 创建预约
     */
    @Operation(summary = "创建预约")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody ReservationDTO dto) {
        reservationService.create(dto);
        return Result.successMessage("预约成功");
    }

    /**
     * 取消预约
     */
    @Operation(summary = "取消预约")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        reservationService.cancel(id);
        return Result.successMessage("取消成功");
    }

    /**
     * 审批预约
     */
    @Operation(summary = "审批预约")
    @PutMapping("/approve")
    public Result<Void> approve(@Valid @RequestBody ApprovalDTO dto) {
        reservationService.approve(dto);
        return Result.successMessage("审批成功");
    }

    /**
     * 检查时间冲突
     */
    @Operation(summary = "检查时间冲突")
    @GetMapping("/check-conflict")
    public Result<Map<String, Object>> checkConflict(
            @RequestParam Long roomId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(required = false) Long excludeId) {
        Map<String, Object> result = reservationService.checkConflict(roomId, startTime, endTime, excludeId);
        return Result.success(result);
    }

    /**
     * 获取预约统计
     */
    @Operation(summary = "获取预约统计")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = reservationService.getStatistics();
        return Result.success(stats);
    }

    /**
     * 获取我的预约历史
     */
    @Operation(summary = "获取我的预约历史")
    @GetMapping("/my-history")
    public Result<List<MeetingReservation>> getMyHistory() {
        List<MeetingReservation> history = reservationService.getMyHistory();
        return Result.success(history);
    }
}
