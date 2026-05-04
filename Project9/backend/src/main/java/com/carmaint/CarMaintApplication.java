package com.carmaint;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.carmaint.mapper")
public class CarMaintApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarMaintApplication.class, args);
    }
}
