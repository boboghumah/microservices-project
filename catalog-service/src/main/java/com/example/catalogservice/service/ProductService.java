package com.example.catalogservice.service;

import com.example.catalogservice.entity.ProductEntity;
import com.example.catalogservice.exception.NotFoundException;
import com.example.catalogservice.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductEntity> listAll() {
        return productRepository.findAll();
    }

    public ProductEntity getById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product not found: " + productId));
    }
}
