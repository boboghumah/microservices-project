package com.example.customerordersapi.dto;

import java.math.BigDecimal;

public record CatalogProductResponse(
        Long id,
        String name,
        BigDecimal price,
        Integer stockQuantity
) {
}
