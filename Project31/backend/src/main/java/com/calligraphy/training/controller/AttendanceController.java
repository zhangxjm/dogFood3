package com.calligraphy.training.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.calligraphy.training.common.Result;
import com.calligraphy.training.entity.Attendance;
import com.calligraphy.training.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @GetMapping("/list")
    public Result<Page<Attendance>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate attendanceDate) {
        Page<Attendance> result = attendanceService.pageList(page, size, studentId, courseId, teacherId, attendanceDate);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Attendance> getById(@PathVariable Long id) {
        Attendance attendance = attendanceService.getById(id);
        return Result.success(attendance);
    }

    @PostMapping("/check-in")
    public Result<Boolean> checkIn(@RequestBody Attendance attendance) {
        boolean result = attendanceService.checkIn(attendance);
        return Result.success("打卡成功，已自动扣减课时", result);
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Attendance attendance) {
        boolean result = attendanceService.updateById(attendance);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = attendanceService.removeById(id);
        return Result.success(result);
    }

    @DeleteMapping("/batch")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean result = attendanceService.removeByIds(ids);
        return Result.success(result);
    }
}