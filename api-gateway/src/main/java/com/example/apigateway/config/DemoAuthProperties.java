package com.example.apigateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "demo.auth")
public record DemoAuthProperties(
        String username,
        String password
) {
}
