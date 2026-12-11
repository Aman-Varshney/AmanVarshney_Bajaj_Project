package com.mms.productionservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class ProductValidationService {

    private final RestClient restClient;

    public ProductValidationService(
            @Value("${app.inventory-service.url}") String inventoryUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(inventoryUrl)
                .build();
    }

    public void validateProduct(Long productId) {

        try {
            restClient.get()
                    .uri("/api/products/{id}", productId)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientException ex) {
            throw new RuntimeException(
                    "Product does not exist in Inventory-Service");
        }
    }
}

