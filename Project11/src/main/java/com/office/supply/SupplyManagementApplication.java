package com.office.supply;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.office.supply.mapper")
public class SupplyManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(SupplyManagementApplication.class, args);
        System.out.println("========================================");
        System.out.println("  企业办公用品申领系统启动成功！");
        System.out.println("  访问地址: http://localhost:8080");
        System.out.println("  管理员账号: admin / 123456");
        System.out.println("  普通员工账号: user / 123456");
        System.out.println("========================================");
    }
}