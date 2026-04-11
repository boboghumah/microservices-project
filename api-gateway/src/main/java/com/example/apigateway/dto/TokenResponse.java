package com.example.apigateway.dto;

import java.time.Instant;

public record TokenResponse(
        String token,
        Instant expiresAt
) {
}
