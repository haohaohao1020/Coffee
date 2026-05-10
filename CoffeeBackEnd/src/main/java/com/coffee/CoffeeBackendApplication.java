package com.coffee;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.coffee.mapper")
public class CoffeeBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(CoffeeBackendApplication.class, args);
    }
}
