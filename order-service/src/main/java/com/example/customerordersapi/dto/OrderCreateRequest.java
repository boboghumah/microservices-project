package com.example.customerordersapi.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record OrderCreateRequest(
        @NotNull(message = "orderDate is required")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate orderDate,

        @NotNull(message = "productId is required")
        @Positive(message = "productId must be > 0")
        Long productId,

        @NotNull(message = "quantity is required")
        @Positive(message = "quantity must be > 0")
        Integer quantity
) {}
