package com.meeting.controller;

import com.meeting.common.PageResult;
import com.meeting.common.Result;
import com.meeting.entity.MeetingRoom;
import com.meeting.service.MeetingRoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 会议室控制器
 * 
 * @author Meeting Room System
 */
@Tag(name = "会议室管理", description = "会议室的增删改查")
@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class MeetingRoomController {

    private final MeetingRoomService meetingRoomService;

    /**
     * 分页查询会议室列表
     */
    @Operation(summary = "分页查询会议室列表")
    @GetMapping
    public Result<PageResult<MeetingRoom>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        PageResult<MeetingRoom> result = meetingRoomService.list(pageNum, pageSize, keyword, status);
        return Result.success(result);
    }

    /**
     * 获取所有可用的会议室
     */
    @Operation(summary = "获取所有可用的会议室")
    @GetMapping("/available")
    public Result<List<MeetingRoom>> listAvailable() {
        List<MeetingRoom> rooms = meetingRoomService.listAvailable();
        return Result.success(rooms);
    }

    /**
     * 获取会议室详情
     */
    @Operation(summary = "获取会议室详情")
    @GetMapping("/{id}")
    public Result<MeetingRoom> getById(@PathVariable Long id) {
        MeetingRoom room = meetingRoomService.getById(id);
        return Result.success(room);
    }

    /**
     * 新增会议室
     */
    @Operation(summary = "新增会议室")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Result<Void> add(@RequestBody MeetingRoom room) {
        meetingRoomService.add(room);
        return Result.success();
    }

    /**
     * 更新会议室
     */
    @Operation(summary = "更新会议室")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody MeetingRoom room) {
        room.setId(id);
        meetingRoomService.update(room);
        return Result.success();
    }

    /**
     * 删除会议室
     */
    @Operation(summary = "删除会议室")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        meetingRoomService.delete(id);
        return Result.success();
    }

    /**
     * 更新会议室状态
     */
    @Operation(summary = "更新会议室状态")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        meetingRoomService.updateStatus(id, status);
        return Result.success();
    }
}
