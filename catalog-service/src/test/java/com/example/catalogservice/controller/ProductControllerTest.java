package com.example.catalogservice.controller;

import com.example.catalogservice.entity.ProductEntity;
import com.example.catalogservice.exception.GlobalExceptionHandler;
import com.example.catalogservice.exception.NotFoundException;
import com.example.catalogservice.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.ObjectMapper;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import(GlobalExceptionHandler.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductService productService;

    @Test
    void listProducts_returnsSeededShape() throws Exception {
        ProductEntity product = new ProductEntity("Laptop", new BigDecimal("999.99"), 5);
        ReflectionTestUtils.setField(product, "id", 1L);
        when(productService.listAll()).thenReturn(List.of(product));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Laptop"))
                .andExpect(jsonPath("$[0].price").value(999.99))
                .andExpect(jsonPath("$[0].stockQuantity").value(5));
    }

    @Test
    void getInternalProduct_returnsOneProduct() throws Exception {
        ProductEntity product = new ProductEntity("Laptop", new BigDecimal("999.99"), 5);
        ReflectionTestUtils.setField(product, "id", 1L);
        when(productService.getById(1L)).thenReturn(product);

        mockMvc.perform(get("/internal/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.stockQuantity").value(5));
    }

    @Test
    void getInternalProduct_returnsNotFoundWhenMissing() throws Exception {
        when(productService.getById(99L)).thenThrow(new NotFoundException("Product not found: 99"));

        mockMvc.perform(get("/internal/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }
}
