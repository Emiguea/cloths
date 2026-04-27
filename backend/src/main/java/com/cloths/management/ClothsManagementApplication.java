package com.cloths.management;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.cloths.management.mapper")
public class ClothsManagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(ClothsManagementApplication.class, args);
    }
}
