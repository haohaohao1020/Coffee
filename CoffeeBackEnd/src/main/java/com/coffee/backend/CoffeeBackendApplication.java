package com.coffee.backend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@MapperScan("com.coffee.backend.mapper")
@EnableTransactionManagement
public class CoffeeBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(CoffeeBackendApplication.class, args);
    }
}
