package com.billiard.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.billiard.dto.MemberRechargeDTO;
import com.billiard.entity.Member;
import com.billiard.entity.MemberRecharge;
import com.billiard.mapper.MemberMapper;
import com.billiard.mapper.MemberRechargeMapper;
import com.billiard.service.MemberRechargeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberRechargeServiceImpl extends ServiceImpl<MemberRechargeMapper, MemberRecharge> implements MemberRechargeService {

    private final MemberMapper memberMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberRecharge recharge(MemberRechargeDTO dto, Long operatorId) {
        Member member = memberMapper.selectById(dto.getMemberId());
        if (member == null) {
            throw new IllegalArgumentException("会员不存在");
        }
        
        BigDecimal rechargeAmount = dto.getRechargeAmount() != null ? dto.getRechargeAmount() : BigDecimal.ZERO;
        BigDecimal giftAmount = dto.getGiftAmount() != null ? dto.getGiftAmount() : BigDecimal.ZERO;
        BigDecimal totalAmount = rechargeAmount.add(giftAmount);
        
        if (rechargeAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("充值金额必须大于0");
        }
        
        MemberRecharge recharge = new MemberRecharge();
        recharge.setRechargeNo("RCH" + IdUtil.getSnowflakeNextIdStr());
        recharge.setMemberId(dto.getMemberId());
        recharge.setRechargeAmount(rechargeAmount);
        recharge.setGiftAmount(giftAmount);
        recharge.setTotalAmount(totalAmount);
        recharge.setPaymentMethod(StringUtils.hasText(dto.getPaymentMethod()) ? dto.getPaymentMethod() : "WECHAT");
        recharge.setOperatorId(operatorId);
        recharge.setRemark(dto.getRemark());
        
        this.save(recharge);
        
        member.setBalance(member.getBalance().add(totalAmount));
        member.setTotalRecharge(member.getTotalRecharge().add(rechargeAmount));
        memberMapper.updateById(member);
        
        log.info("会员 {} 充值成功: 充值{}元, 赠送{}元, 总计{}元", 
                member.getName(), rechargeAmount, giftAmount, totalAmount);
        
        return recharge;
    }

    @Override
    public Page<MemberRecharge> pageRecharge(Integer current, Integer size, Long memberId,
                                               LocalDateTime startTime, LocalDateTime endTime) {
        Page<MemberRecharge> page = new Page<>(current, size);
        LambdaQueryWrapper<MemberRecharge> wrapper = new LambdaQueryWrapper<>();
        
        if (memberId != null) {
            wrapper.eq(MemberRecharge::getMemberId, memberId);
        }
        if (startTime != null) {
            wrapper.ge(MemberRecharge::getCreateTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(MemberRecharge::getCreateTime, endTime);
        }
        wrapper.orderByDesc(MemberRecharge::getCreateTime);
        
        return this.page(page, wrapper);
    }
}
