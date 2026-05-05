package com.billiard.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.billiard.entity.Member;

public interface MemberService extends IService<Member> {
    
    Page<Member> pageMember(Integer current, Integer size, String name, String phone, Integer status);
    
    Member getByPhone(String phone);
    
    boolean createMember(Member member);
    
    boolean updateMember(Member member);
    
    boolean deleteMember(Long id);
}
