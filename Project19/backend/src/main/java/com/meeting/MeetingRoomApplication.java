package com.meeting;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 企业会议室预约审批系统启动类
 * 
 * @author Meeting Room System
 */
@SpringBootApplication
@MapperScan("com.meeting.mapper")
public class MeetingRoomApplication {

    public static void main(String[] args) {
        SpringApplication.run(MeetingRoomApplication.class, args);
        System.out.println("========================================");
        System.out.println("  会议室预约审批系统启动成功!");
        System.out.println("  访问地址: http://localhost:8080");
        System.out.println("========================================");
    }
}
