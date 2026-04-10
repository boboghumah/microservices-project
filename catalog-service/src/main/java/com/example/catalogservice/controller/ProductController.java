package com.example.catalogservice.controller;

import com.example.catalogservice.dto.ProductResponse;
import com.example.catalogservice.mapper.ProductMapper;
import com.example.catalogservice.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/api/products")
    public List<ProductResponse> listProducts() {
        return productService.listAll()
                .stream()
                .map(ProductMapper::toResponse)
                .toList();
    }

    @GetMapping("/internal/products/{productId}")
    public ProductResponse getInternalProduct(@PathVariable Long productId) {
        return ProductMapper.toResponse(productService.getById(productId));
    }
}
