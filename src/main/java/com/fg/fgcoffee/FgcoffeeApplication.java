package com.fg.fgcoffee;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.fg.fgcoffee.mapper")
public class FgcoffeeApplication {
    public static void main(String[] args) {
        SpringApplication.run(FgcoffeeApplication.class, args);
    }
}
