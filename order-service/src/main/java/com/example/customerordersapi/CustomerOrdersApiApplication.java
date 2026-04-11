package com.example.customerordersapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class CustomerOrdersApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerOrdersApiApplication.class, args);
    }

}
