package com.calligraphy.training;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.calligraphy.training.mapper")
public class CalligraphyTrainingApplication {

    public static void main(String[] args) {
        SpringApplication.run(CalligraphyTrainingApplication.class, args);
    }
}