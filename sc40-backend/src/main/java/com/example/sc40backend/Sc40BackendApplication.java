package com.example.sc40backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class Sc40BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(Sc40BackendApplication.class, args);
    }
}