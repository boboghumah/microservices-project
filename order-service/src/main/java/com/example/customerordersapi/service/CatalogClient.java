package com.example.customerordersapi.service;

import com.example.customerordersapi.dto.CatalogProductResponse;
import com.example.customerordersapi.exception.NotFoundException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpClientErrorException;

@Service
public class CatalogClient {

    private final RestClient restClient;

    public CatalogClient(RestClient restClient) {
        this.restClient = restClient;
    }

    @Retryable(
            retryFor = RestClientException.class,
            maxAttemptsExpression = "${catalog.client.retry.max-attempts:3}",
            backoff = @Backoff(delayExpression = "${catalog.client.retry.backoff-ms:300}")
    )
    public CatalogProductResponse getProduct(Long productId) {
        try {
            return restClient.get()
                    .uri("http://catalog-service/internal/products/{productId}", productId)
                    .retrieve()
                    .body(CatalogProductResponse.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new NotFoundException("Product not found: " + productId);
        }
    }
}
