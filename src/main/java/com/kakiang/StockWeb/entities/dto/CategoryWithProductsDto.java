package com.kakiang.StockWeb.entities.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kakiang.StockWeb.entities.Category;
import com.kakiang.StockWeb.entities.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public record CategoryWithProductsDto(
        Long id,
        @JsonProperty("category_code") String categoryCode,
        @JsonProperty("category_name") String categoryName,
        Set<ProductWithoutCategoryDto> products) {

    public CategoryWithProductsDto(Category category) {
        this(
                category.getId(),
                category.getCategoryCode(),
                category.getCategoryName(),
                (category.getProducts() != null)
                        ? category.getProducts().stream().map(ProductWithoutCategoryDto::new).collect(Collectors.toSet())
                        : java.util.Collections.emptySet()
                );
    }

    public record ProductWithoutCategoryDto(
            Long id,
            @JsonProperty("product_code") String productCode,
            @JsonProperty("product_name") String productName,
            @JsonProperty("price") BigDecimal price
    ) {

        public ProductWithoutCategoryDto(Product product) {
            this(
                    product.getId(),
                    product.getProductCode(),
                    product.getProductName(),
                    product.getPrice());

        }

    }
}



