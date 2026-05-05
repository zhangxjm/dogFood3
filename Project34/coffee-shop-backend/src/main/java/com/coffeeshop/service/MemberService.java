package com.coffeeshop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.coffeeshop.entity.Member;
import com.coffeeshop.mapper.MemberMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class MemberService extends ServiceImpl<MemberMapper, Member> {

    public List<Member> getAllActive() {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getDeleted, 0)
               .orderByDesc(Member::getCreateTime);
        return list(wrapper);
    }

    public Member getByPhone(String phone) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getPhone, phone)
               .eq(Member::getDeleted, 0);
        return getOne(wrapper);
    }

    public boolean saveMember(Member member) {
        if (member.getId() == null) {
            member.setMemberNo(generateMemberNo());
            member.setCreateTime(LocalDateTime.now());
            member.setBalance(BigDecimal.ZERO);
            member.setPoints(BigDecimal.ZERO);
            member.setLevel(1);
            member.setDeleted(0);
        }
        member.setUpdateTime(LocalDateTime.now());
        return saveOrUpdate(member);
    }

    public boolean deleteMember(Long id) {
        Member member = getById(id);
        if (member != null) {
            member.setDeleted(1);
            member.setUpdateTime(LocalDateTime.now());
            return updateById(member);
        }
        return false;
    }

    public boolean addPoints(Long memberId, BigDecimal points) {
        Member member = getById(memberId);
        if (member != null) {
            member.setPoints(member.getPoints().add(points));
            member.setUpdateTime(LocalDateTime.now());
            return updateById(member);
        }
        return false;
    }

    public boolean deductPoints(Long memberId, BigDecimal points) {
        Member member = getById(memberId);
        if (member != null && member.getPoints().compareTo(points) >= 0) {
            member.setPoints(member.getPoints().subtract(points));
            member.setUpdateTime(LocalDateTime.now());
            return updateById(member);
        }
        return false;
    }

    public boolean recharge(Long memberId, BigDecimal amount) {
        Member member = getById(memberId);
        if (member != null) {
            member.setBalance(member.getBalance().add(amount));
            member.setUpdateTime(LocalDateTime.now());
            return updateById(member);
        }
        return false;
    }

    private String generateMemberNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return "VIP" + date + random;
    }
}