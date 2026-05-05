package com.employee.training;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.employee.training.mapper")
public class TrainingExamApplication {
    public static void main(String[] args) {
        SpringApplication.run(TrainingExamApplication.class, args);
    }
}
