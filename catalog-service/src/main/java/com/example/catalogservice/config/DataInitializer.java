package com.example.catalogservice.config;

import com.example.catalogservice.entity.ProductEntity;
import com.example.catalogservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedProducts(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() > 0) {
                return;
            }

            productRepository.save(new ProductEntity("Laptop", new BigDecimal("999.99"), 5));
            productRepository.save(new ProductEntity("Mechanical Keyboard", new BigDecimal("120.00"), 20));
            productRepository.save(new ProductEntity("USB-C Dock", new BigDecimal("85.50"), 12));
        };
    }
}
