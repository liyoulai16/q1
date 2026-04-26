package com.office;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.office.mapper")
public class SmartOfficeApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartOfficeApplication.class, args);
    }
}
