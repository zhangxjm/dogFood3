package com.survey;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 问卷调研系统启动类
 */
@SpringBootApplication
@MapperScan("com.survey.mapper")
public class SurveyApplication {

    public static void main(String[] args) {
        SpringApplication.run(SurveyApplication.class, args);
        System.out.println("================================");
        System.out.println("问卷调研系统启动成功!");
        System.out.println("访问地址: http://localhost:8080");
        System.out.println("================================");
    }
}
