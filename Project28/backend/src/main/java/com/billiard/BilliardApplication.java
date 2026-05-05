package com.billiard;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.billiard.mapper")
public class BilliardApplication {

    public static void main(String[] args) {
        SpringApplication.run(BilliardApplication.class, args);
    }
}
