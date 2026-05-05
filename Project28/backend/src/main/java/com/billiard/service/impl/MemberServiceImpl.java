package com.billiard.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.billiard.entity.Member;
import com.billiard.mapper.MemberMapper;
import com.billiard.service.MemberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

    @Override
    public Page<Member> pageMember(Integer current, Integer size, String name, String phone, Integer status) {
        Page<Member> page = new Page<>(current, size);
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(name)) {
            wrapper.like(Member::getName, name);
        }
        if (StringUtils.hasText(phone)) {
            wrapper.like(Member::getPhone, phone);
        }
        if (status != null) {
            wrapper.eq(Member::getStatus, status);
        }
        wrapper.orderByDesc(Member::getCreateTime);
        
        return this.page(page, wrapper);
    }

    @Override
    public Member getByPhone(String phone) {
        return this.getOne(new LambdaQueryWrapper<Member>()
                .eq(Member::getPhone, phone));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createMember(Member member) {
        Member exist = getByPhone(member.getPhone());
        if (exist != null) {
            throw new IllegalArgumentException("手机号已存在");
        }
        
        member.setMemberNo("MEM" + IdUtil.getSnowflakeNextIdStr().substring(0, 10));
        member.setBalance(BigDecimal.ZERO);
        member.setTotalRecharge(BigDecimal.ZERO);
        member.setTotalConsumeCount(0);
        member.setTotalConsumeAmount(BigDecimal.ZERO);
        member.setStatus(1);
        member.setDeleted(0);
        
        return this.save(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateMember(Member member) {
        Member exist = this.getById(member.getId());
        if (exist == null) {
            throw new IllegalArgumentException("会员不存在");
        }
        
        Member samePhone = this.getOne(new LambdaQueryWrapper<Member>()
                .eq(Member::getPhone, member.getPhone())
                .ne(Member::getId, member.getId()));
        if (samePhone != null) {
            throw new IllegalArgumentException("手机号已存在");
        }
        
        member.setBalance(null);
        member.setTotalRecharge(null);
        member.setTotalConsumeCount(null);
        member.setTotalConsumeAmount(null);
        
        return this.updateById(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteMember(Long id) {
        Member member = this.getById(id);
        if (member == null) {
            throw new IllegalArgumentException("会员不存在");
        }
        if (member.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalArgumentException("会员尚有余额，无法删除");
        }
        
        return this.removeById(id);
    }
}
