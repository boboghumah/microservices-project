package com.example.catalogservice.service;

import com.example.catalogservice.entity.ProductEntity;
import com.example.catalogservice.exception.NotFoundException;
import com.example.catalogservice.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void listAll_returnsProducts() {
        when(productRepository.findAll()).thenReturn(List.of(
                new ProductEntity("Laptop", new BigDecimal("999.99"), 5)
        ));

        assertEquals(1, productService.listAll().size());
    }

    @Test
    void getById_returnsProductWhenPresent() {
        ProductEntity product = new ProductEntity("Laptop", new BigDecimal("999.99"), 5);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertEquals("Laptop", productService.getById(1L).getName());
    }

    @Test
    void getById_throwsWhenMissing() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> productService.getById(99L));
    }
}
