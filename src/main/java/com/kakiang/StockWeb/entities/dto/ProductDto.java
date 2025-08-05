package com.kakiang.StockWeb.entities.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kakiang.StockWeb.entities.Product;

import java.math.BigDecimal;

public record ProductDto(
        Long id,
        @JsonProperty("product_code") String productCode,
        @JsonProperty("product_name") String productName,
        @JsonProperty("price") BigDecimal price,
        @JsonProperty("category") CategoryDto category) {

    public ProductDto(Product product) {
        this(
                product.getId(),
                product.getProductCode(),
                product.getProductName(),
                product.getPrice(),
                new CategoryDto(product.getCategory())
        );
    }
}
