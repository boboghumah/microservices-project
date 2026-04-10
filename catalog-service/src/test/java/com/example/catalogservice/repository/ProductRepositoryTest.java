package com.example.catalogservice.repository;

import com.example.catalogservice.entity.ProductEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Test
    void save_persistsProduct() {
        ProductEntity product = productRepository.save(new ProductEntity("Laptop", new BigDecimal("999.99"), 5));

        assertEquals(1L, productRepository.count());
        assertEquals("Laptop", product.getName());
    }
}
