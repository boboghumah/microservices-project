package com.example.catalogservice.mapper;

import com.example.catalogservice.dto.ProductResponse;
import com.example.catalogservice.entity.ProductEntity;

public final class ProductMapper {

    private ProductMapper() {
    }

    public static ProductResponse toResponse(ProductEntity product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getStockQuantity()
        );
    }
}
