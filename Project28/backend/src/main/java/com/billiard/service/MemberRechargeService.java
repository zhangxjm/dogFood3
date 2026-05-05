package com.billiard.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.billiard.dto.MemberRechargeDTO;
import com.billiard.entity.MemberRecharge;

import java.time.LocalDateTime;

public interface MemberRechargeService extends IService<MemberRecharge> {
    
    MemberRecharge recharge(MemberRechargeDTO dto, Long operatorId);
    
    Page<MemberRecharge> pageRecharge(Integer current, Integer size, Long memberId, 
                                        LocalDateTime startTime, LocalDateTime endTime);
}
