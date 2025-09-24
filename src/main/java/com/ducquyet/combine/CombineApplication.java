package com.ducquyet.combine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CombineApplication {

    public static void main(String[] args) {
        SpringApplication.run(CombineApplication.class, args);
        System.out.println("Server Combine is running");
    }
}
