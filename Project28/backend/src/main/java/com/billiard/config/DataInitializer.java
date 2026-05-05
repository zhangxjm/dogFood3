package com.billiard.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.billiard.entity.Member;
import com.billiard.entity.Table;
import com.billiard.entity.User;
import com.billiard.mapper.MemberMapper;
import com.billiard.mapper.TableMapper;
import com.billiard.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final UserMapper userMapper;
    private final TableMapper tableMapper;
    private final MemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional(rollbackFor = Exception.class)
    public void initData() {
        log.info("开始初始化数据...");
        
        initUsers();
        initTables();
        initMembers();
        
        log.info("数据初始化完成");
    }

    private void initUsers() {
        Long adminCount = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, "admin"));
        
        if (adminCount == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setNickname("管理员");
            admin.setPhone("13800138000");
            admin.setRole("ADMIN");
            admin.setStatus(1);
            admin.setDeleted(0);
            userMapper.insert(admin);
            log.info("创建默认管理员用户: admin / 123456");
        }
        
        Long staffCount = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, "staff"));
        
        if (staffCount == 0) {
            User staff = new User();
            staff.setUsername("staff");
            staff.setPassword(passwordEncoder.encode("123456"));
            staff.setNickname("员工");
            staff.setPhone("13800138001");
            staff.setRole("STAFF");
            staff.setStatus(1);
            staff.setDeleted(0);
            userMapper.insert(staff);
            log.info("创建默认员工用户: staff / 123456");
        }
    }

    private void initTables() {
        Long tableCount = tableMapper.selectCount(null);
        
        if (tableCount == 0) {
            Table t1 = new Table();
            t1.setTableNo("T001");
            t1.setType("中式八球");
            t1.setHourlyRate(new BigDecimal("28.00"));
            t1.setStatus(0);
            t1.setDescription("标准中式八球桌");
            t1.setDeleted(0);
            tableMapper.insert(t1);
            
            Table t2 = new Table();
            t2.setTableNo("T002");
            t2.setType("中式八球");
            t2.setHourlyRate(new BigDecimal("28.00"));
            t2.setStatus(0);
            t2.setDescription("标准中式八球桌");
            t2.setDeleted(0);
            tableMapper.insert(t2);
            
            Table t3 = new Table();
            t3.setTableNo("T003");
            t3.setType("中式八球");
            t3.setHourlyRate(new BigDecimal("28.00"));
            t3.setStatus(0);
            t3.setDescription("标准中式八球桌");
            t3.setDeleted(0);
            tableMapper.insert(t3);
            
            Table t4 = new Table();
            t4.setTableNo("T004");
            t4.setType("斯诺克");
            t4.setHourlyRate(new BigDecimal("48.00"));
            t4.setStatus(0);
            t4.setDescription("斯诺克球桌");
            t4.setDeleted(0);
            tableMapper.insert(t4);
            
            Table t5 = new Table();
            t5.setTableNo("T005");
            t5.setType("斯诺克");
            t5.setHourlyRate(new BigDecimal("48.00"));
            t5.setStatus(0);
            t5.setDescription("斯诺克球桌");
            t5.setDeleted(0);
            tableMapper.insert(t5);
            
            Table t6 = new Table();
            t6.setTableNo("T006");
            t6.setType("九球");
            t6.setHourlyRate(new BigDecimal("38.00"));
            t6.setStatus(0);
            t6.setDescription("九球桌");
            t6.setDeleted(0);
            tableMapper.insert(t6);
            
            log.info("创建默认球桌数据: 6张球桌");
        }
    }

    private void initMembers() {
        Long memberCount = memberMapper.selectCount(null);
        
        if (memberCount == 0) {
            Member m1 = new Member();
            m1.setMemberNo("MEM001");
            m1.setName("张三");
            m1.setPhone("13900139001");
            m1.setGender("男");
            m1.setBalance(new BigDecimal("500.00"));
            m1.setTotalRecharge(new BigDecimal("500.00"));
            m1.setTotalConsumeCount(0);
            m1.setTotalConsumeAmount(new BigDecimal("0.00"));
            m1.setStatus(1);
            m1.setDeleted(0);
            memberMapper.insert(m1);
            
            Member m2 = new Member();
            m2.setMemberNo("MEM002");
            m2.setName("李四");
            m2.setPhone("13900139002");
            m2.setGender("女");
            m2.setBalance(new BigDecimal("300.00"));
            m2.setTotalRecharge(new BigDecimal("300.00"));
            m2.setTotalConsumeCount(0);
            m2.setTotalConsumeAmount(new BigDecimal("0.00"));
            m2.setStatus(1);
            m2.setDeleted(0);
            memberMapper.insert(m2);
            
            Member m3 = new Member();
            m3.setMemberNo("MEM003");
            m3.setName("王五");
            m3.setPhone("13900139003");
            m3.setGender("男");
            m3.setBalance(new BigDecimal("1000.00"));
            m3.setTotalRecharge(new BigDecimal("1000.00"));
            m3.setTotalConsumeCount(0);
            m3.setTotalConsumeAmount(new BigDecimal("0.00"));
            m3.setStatus(1);
            m3.setDeleted(0);
            memberMapper.insert(m3);
            
            log.info("创建默认会员数据: 3个会员");
        }
    }
}
