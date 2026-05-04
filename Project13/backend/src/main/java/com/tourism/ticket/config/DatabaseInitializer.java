package com.tourism.ticket.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tourism.ticket.entity.Attraction;
import com.tourism.ticket.entity.LimitSetting;
import com.tourism.ticket.entity.Role;
import com.tourism.ticket.entity.TicketType;
import com.tourism.ticket.entity.User;
import com.tourism.ticket.entity.UserRole;
import com.tourism.ticket.mapper.AttractionMapper;
import com.tourism.ticket.mapper.LimitSettingMapper;
import com.tourism.ticket.mapper.RoleMapper;
import com.tourism.ticket.mapper.TicketTypeMapper;
import com.tourism.ticket.mapper.UserMapper;
import com.tourism.ticket.mapper.UserRoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseInitializer implements CommandLineRunner {

    private final RoleMapper roleMapper;
    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final AttractionMapper attractionMapper;
    private final TicketTypeMapper ticketTypeMapper;
    private final LimitSettingMapper limitSettingMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        initRoles();
        initAdminUser();
        initAttractions();
        log.info("数据库初始化完成");
    }

    private void initRoles() {
        if (roleMapper.selectCount(new LambdaQueryWrapper<>()) > 0) {
            return;
        }

        Role adminRole = new Role();
        adminRole.setRoleName("超级管理员");
        adminRole.setRoleCode("ADMIN");
        adminRole.setDescription("系统超级管理员");
        adminRole.setCreateTime(LocalDateTime.now());
        adminRole.setUpdateTime(LocalDateTime.now());
        adminRole.setDeleted(0);
        roleMapper.insert(adminRole);

        Role managerRole = new Role();
        managerRole.setRoleName("景区管理员");
        managerRole.setRoleCode("MANAGER");
        managerRole.setDescription("景区运营管理员");
        managerRole.setCreateTime(LocalDateTime.now());
        managerRole.setUpdateTime(LocalDateTime.now());
        managerRole.setDeleted(0);
        roleMapper.insert(managerRole);

        Role userRole = new Role();
        userRole.setRoleName("普通用户");
        userRole.setRoleCode("USER");
        userRole.setDescription("普通注册用户");
        userRole.setCreateTime(LocalDateTime.now());
        userRole.setUpdateTime(LocalDateTime.now());
        userRole.setDeleted(0);
        roleMapper.insert(userRole);

        log.info("角色初始化完成");
    }

    private void initAdminUser() {
        User admin = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, "admin")
        );

        if (admin != null) {
            return;
        }

        User user = new User();
        user.setUsername("admin");
        user.setPassword(passwordEncoder.encode("admin123"));
        user.setRealName("管理员");
        user.setPhone("13800138000");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setDeleted(0);
        userMapper.insert(user);

        Role adminRole = roleMapper.selectOne(
                new LambdaQueryWrapper<Role>().eq(Role::getRoleCode, "ADMIN")
        );

        if (adminRole != null) {
            UserRole userRole = new UserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(adminRole.getId());
            userRole.setCreateTime(LocalDateTime.now());
            userRoleMapper.insert(userRole);
        }

        log.info("管理员用户初始化完成，账号: admin, 密码: admin123");
    }

    private void initAttractions() {
        if (attractionMapper.selectCount(new LambdaQueryWrapper<>()) > 0) {
            return;
        }

        Attraction gugong = createAttraction(
                "故宫博物院",
                "北京故宫博物院是中国明清两代的皇家宫殿，旧称为紫禁城，位于北京中轴线的中心，是中国古代宫廷建筑之精华。",
                "北京市东城区景山前街4号",
                "08:30-17:00(停止售票16:10,最晚入园16:10)",
                "/uploads/gugong.jpg",
                1
        );

        Attraction badaling = createAttraction(
                "八达岭长城",
                "八达岭长城，位于北京市延庆区军都山关沟古道北口。是中国古代伟大的防御工程万里长城的重要组成部分，是明长城的一个隘口。",
                "北京市延庆区八达岭镇",
                "06:30-19:00",
                "/uploads/badaling.jpg",
                2
        );

        Attraction yiheyuan = createAttraction(
                "颐和园",
                "颐和园，中国清朝时期皇家园林，前身为清漪园，坐落在北京西郊，距城区15公里，占地约290公顷，与圆明园毗邻。",
                "北京市海淀区新建宫门路19号",
                "06:30-18:00(最晚入园17:00)",
                "/uploads/yiheyuan.jpg",
                3
        );

        initTicketTypes(gugong.getId(), badaling.getId(), yiheyuan.getId());
        initLimitSettings(gugong.getId(), badaling.getId(), yiheyuan.getId());

        log.info("景点数据初始化完成");
    }

    private Attraction createAttraction(String name, String description, String address, 
                                          String openTime, String image, int sort) {
        Attraction attraction = new Attraction();
        attraction.setName(name);
        attraction.setDescription(description);
        attraction.setAddress(address);
        attraction.setOpenTime(openTime);
        attraction.setImage(image);
        attraction.setStatus(1);
        attraction.setSort(sort);
        attraction.setCreateTime(LocalDateTime.now());
        attraction.setUpdateTime(LocalDateTime.now());
        attraction.setDeleted(0);
        attractionMapper.insert(attraction);
        return attraction;
    }

    private void initTicketTypes(Long gugongId, Long badalingId, Long yiheyuanId) {
        createTicketType(gugongId, "旺季成人票", new BigDecimal("60.00"), new BigDecimal("60.00"), 
                "4月1日-10月31日，成人票", 1, 1);
        createTicketType(gugongId, "淡季成人票", new BigDecimal("40.00"), new BigDecimal("40.00"),
                "11月1日-3月31日，成人票", 1, 2);
        createTicketType(gugongId, "学生票", new BigDecimal("20.00"), new BigDecimal("20.00"),
                "全日制本科及以下学历学生凭有效证件", 1, 3);

        createTicketType(badalingId, "旺季成人票", new BigDecimal("45.00"), new BigDecimal("45.00"),
                "4月1日-10月31日，成人票", 1, 1);
        createTicketType(badalingId, "淡季成人票", new BigDecimal("40.00"), new BigDecimal("40.00"),
                "11月1日-3月31日，成人票", 1, 2);

        createTicketType(yiheyuanId, "旺季成人票", new BigDecimal("30.00"), new BigDecimal("30.00"),
                "4月1日-10月31日，成人票", 1, 1);
        createTicketType(yiheyuanId, "淡季成人票", new BigDecimal("20.00"), new BigDecimal("20.00"),
                "11月1日-3月31日，成人票", 1, 2);
    }

    private void createTicketType(Long attractionId, String typeName, BigDecimal price, 
                                   BigDecimal originalPrice, String description, int validDays, int sort) {
        TicketType ticketType = new TicketType();
        ticketType.setAttractionId(attractionId);
        ticketType.setTypeName(typeName);
        ticketType.setPrice(price);
        ticketType.setOriginalPrice(originalPrice);
        ticketType.setDescription(description);
        ticketType.setValidDays(validDays);
        ticketType.setStatus(1);
        ticketType.setSort(sort);
        ticketType.setCreateTime(LocalDateTime.now());
        ticketType.setUpdateTime(LocalDateTime.now());
        ticketType.setDeleted(0);
        ticketTypeMapper.insert(ticketType);
    }

    private void initLimitSettings(Long gugongId, Long badalingId, Long yiheyuanId) {
        createLimitSetting(gugongId, 30000, 10, 7, 24);
        createLimitSetting(badalingId, 50000, 10, 7, 24);
        createLimitSetting(yiheyuanId, 40000, 10, 7, 24);
    }

    private void createLimitSetting(Long attractionId, int dailyQuota, int maxPerOrder,
                                     int advanceBookingDays, int cancelHours) {
        LimitSetting setting = new LimitSetting();
        setting.setAttractionId(attractionId);
        setting.setDailyQuota(dailyQuota);
        setting.setMaxPerOrder(maxPerOrder);
        setting.setAdvanceBookingDays(advanceBookingDays);
        setting.setCancelHours(cancelHours);
        setting.setCreateTime(LocalDateTime.now());
        setting.setUpdateTime(LocalDateTime.now());
        limitSettingMapper.insert(setting);
    }
}