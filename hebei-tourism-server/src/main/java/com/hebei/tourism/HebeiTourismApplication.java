package com.hebei.tourism;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.hebei.tourism.mapper")
@EnableScheduling
public class HebeiTourismApplication {
    public static void main(String[] args) {
        SpringApplication.run(HebeiTourismApplication.class, args);
    }
}
