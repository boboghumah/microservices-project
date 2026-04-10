package com.example.customerordersapi.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OrderResponse(
        Long id,
        LocalDate orderDate,
        Long productId,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal totalAmount
) {}
