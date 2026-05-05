package com.studyroom.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.studyroom.entity.Seat;
import com.studyroom.entity.TimeSlot;
import com.studyroom.entity.User;
import com.studyroom.mapper.SeatMapper;
import com.studyroom.mapper.TimeSlotMapper;
import com.studyroom.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final UserMapper userMapper;
    private final SeatMapper seatMapper;
    private final TimeSlotMapper timeSlotMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("开始初始化数据...");
        
        initUsers();
        initSeats();
        initTimeSlots();
        
        log.info("数据初始化完成");
    }

    private void initUsers() {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        Long count = userMapper.selectCount(queryWrapper);
        
        if (count == 0) {
            log.info("初始化用户数据...");
            
            // 管理员用户
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@studyroom.com");
            admin.setPhone("13800138000");
            admin.setRole("ADMIN");
            admin.setStatus(1);
            userMapper.insert(admin);
            
            // 普通用户1
            User user1 = new User();
            user1.setUsername("user1");
            user1.setPassword(passwordEncoder.encode("user123"));
            user1.setEmail("user1@studyroom.com");
            user1.setPhone("13800138001");
            user1.setRole("USER");
            user1.setStatus(1);
            userMapper.insert(user1);
            
            // 普通用户2
            User user2 = new User();
            user2.setUsername("user2");
            user2.setPassword(passwordEncoder.encode("user123"));
            user2.setEmail("user2@studyroom.com");
            user2.setPhone("13800138002");
            user2.setRole("USER");
            user2.setStatus(1);
            userMapper.insert(user2);
            
            log.info("用户数据初始化完成");
        }
    }

    private void initSeats() {
        LambdaQueryWrapper<Seat> queryWrapper = new LambdaQueryWrapper<>();
        Long count = seatMapper.selectCount(queryWrapper);
        
        if (count == 0) {
            log.info("初始化座位数据...");
            
            // 1楼A区
            insertSeat("A001", 1, "A区", "NORMAL", "一楼A区普通座位");
            insertSeat("A002", 1, "A区", "NORMAL", "一楼A区普通座位");
            insertSeat("A003", 1, "A区", "VIP", "一楼A区VIP座位");
            
            // 2楼B区
            insertSeat("B001", 2, "B区", "NORMAL", "二楼B区普通座位");
            insertSeat("B002", 2, "B区", "NORMAL", "二楼B区普通座位");
            insertSeat("B003", 2, "B区", "VIP", "二楼B区VIP座位");
            
            log.info("座位数据初始化完成");
        }
    }

    private void insertSeat(String seatNumber, int floor, String area, String type, String description) {
        Seat seat = new Seat();
        seat.setSeatNumber(seatNumber);
        seat.setFloor(floor);
        seat.setArea(area);
        seat.setType(type);
        seat.setDescription(description);
        seat.setStatus(1);
        seatMapper.insert(seat);
    }

    private void initTimeSlots() {
        LambdaQueryWrapper<TimeSlot> queryWrapper = new LambdaQueryWrapper<>();
        Long count = timeSlotMapper.selectCount(queryWrapper);
        
        if (count == 0) {
            log.info("初始化时段数据...");
            
            // 上午场
            insertTimeSlot("上午场", LocalTime.of(8, 0), LocalTime.of(12, 0), "上午8点到12点");
            
            // 下午场
            insertTimeSlot("下午场", LocalTime.of(13, 0), LocalTime.of(17, 0), "下午1点到5点");
            
            // 晚上场
            insertTimeSlot("晚上场", LocalTime.of(18, 0), LocalTime.of(22, 0), "晚上6点到10点");
            
            // 全天场
            insertTimeSlot("全天场", LocalTime.of(8, 0), LocalTime.of(22, 0), "全天8点到10点");
            
            log.info("时段数据初始化完成");
        }
    }

    private void insertTimeSlot(String slotName, LocalTime startTime, LocalTime endTime, String description) {
        TimeSlot slot = new TimeSlot();
        slot.setSlotName(slotName);
        slot.setStartTime(startTime);
        slot.setEndTime(endTime);
        slot.setDescription(description);
        slot.setStatus(1);
        timeSlotMapper.insert(slot);
    }
}
