package com.example.customerordersapi.service;

import com.example.customerordersapi.dto.CatalogProductResponse;
import com.example.customerordersapi.exception.NotFoundException;
import com.example.customerordersapi.exception.ServiceUnavailableException;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URI;

@Service
public class CatalogClient {

    private final RestClient restClient;
    private final LoadBalancerClient loadBalancerClient;

    public CatalogClient(RestClient.Builder restClientBuilder, LoadBalancerClient loadBalancerClient) {
        this.restClient = restClientBuilder.build();
        this.loadBalancerClient = loadBalancerClient;
    }

    @Retryable(
            retryFor = RestClientException.class,
            maxAttemptsExpression = "${catalog.client.retry.max-attempts:3}",
            backoff = @Backoff(delayExpression = "${catalog.client.retry.backoff-ms:300}")
    )
    public CatalogProductResponse getProduct(Long productId) {
        ServiceInstance instance = loadBalancerClient.choose("catalog-service");
        if (instance == null) {
            throw new ServiceUnavailableException("No catalog-service instances are currently available.");
        }

        URI productUri = instance.getUri().resolve("/internal/products/" + productId);

        try {
            return restClient.get()
                    .uri(productUri)
                    .retrieve()
                    .body(CatalogProductResponse.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new NotFoundException("Product not found: " + productId);
        }
    }
}
