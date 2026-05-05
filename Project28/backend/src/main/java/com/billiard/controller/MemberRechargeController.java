package com.billiard.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.billiard.common.Result;
import com.billiard.dto.MemberRechargeDTO;
import com.billiard.entity.MemberRecharge;
import com.billiard.service.MemberRechargeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/recharges")
@RequiredArgsConstructor
public class MemberRechargeController {

    private final MemberRechargeService memberRechargeService;

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getDetails() instanceof Long) {
            return (Long) auth.getDetails();
        }
        return 1L;
    }

    @GetMapping
    public Result<Page<MemberRecharge>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime) {
        Page<MemberRecharge> page = memberRechargeService.pageRecharge(current, size, memberId, startTime, endTime);
        return Result.success(page);
    }

    @PostMapping
    public Result<MemberRecharge> recharge(@Valid @RequestBody MemberRechargeDTO dto) {
        Long operatorId = getCurrentUserId();
        MemberRecharge recharge = memberRechargeService.recharge(dto, operatorId);
        return Result.success(recharge);
    }
}
