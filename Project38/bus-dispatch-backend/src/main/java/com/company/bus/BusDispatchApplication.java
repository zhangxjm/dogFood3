package com.company.bus;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.company.bus.mapper")
public class BusDispatchApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(BusDispatchApplication.class, args);
    }
}
