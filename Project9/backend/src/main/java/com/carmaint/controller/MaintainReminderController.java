package com.carmaint.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carmaint.common.PageQuery;
import com.carmaint.common.Result;
import com.carmaint.entity.MaintainReminder;
import com.carmaint.service.MaintainReminderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "保养提醒管理")
@RestController
@RequestMapping("/api/maintainReminder")
@RequiredArgsConstructor
public class MaintainReminderController {

    private final MaintainReminderService maintainReminderService;

    @Operation(summary = "分页查询提醒")
    @GetMapping("/page")
    public Result<List<MaintainReminder>> page(PageQuery pageQuery,
                                                 @RequestParam(required = false) Integer status,
                                                 @RequestParam(required = false) String reminderType) {
        Page<MaintainReminder> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<MaintainReminder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, MaintainReminder::getStatus, status)
                .eq(reminderType != null, MaintainReminder::getReminderType, reminderType)
                .orderByAsc(MaintainReminder::getRemindDate);
        Page<MaintainReminder> result = maintainReminderService.page(page, wrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @Operation(summary = "查询即将到期的提醒")
    @GetMapping("/upcoming")
    public Result<List<MaintainReminder>> getUpcoming() {
        LocalDate today = LocalDate.now();
        LocalDate nextWeek = today.plusDays(7);
        List<MaintainReminder> list = maintainReminderService.list(
                new LambdaQueryWrapper<MaintainReminder>()
                        .eq(MaintainReminder::getStatus, 0)
                        .between(MaintainReminder::getRemindDate, today, nextWeek)
                        .orderByAsc(MaintainReminder::getRemindDate)
        );
        return Result.success(list);
    }

    @Operation(summary = "标记已处理")
    @PostMapping("/handle/{id}")
    public Result<Void> handle(@PathVariable Long id) {
        MaintainReminder reminder = maintainReminderService.getById(id);
        if (reminder != null) {
            reminder.setStatus(2);
            maintainReminderService.updateById(reminder);
        }
        return Result.success();
    }

    @Operation(summary = "删除提醒")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        maintainReminderService.removeById(id);
        return Result.success();
    }
}
