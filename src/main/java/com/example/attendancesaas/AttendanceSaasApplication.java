package com.example.attendancesaas;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.attendancesaas")
public class AttendanceSaasApplication {
    public static void main(String[] args) {
        SpringApplication.run(AttendanceSaasApplication.class, args);
    }
}
