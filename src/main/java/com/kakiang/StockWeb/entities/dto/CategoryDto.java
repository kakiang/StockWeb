package com.kakiang.StockWeb.entities.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kakiang.StockWeb.entities.Category;

public record CategoryDto(
        Long id,
        @JsonProperty("category_code") String categoryCode,
        @JsonProperty("category_name") String categoryName) {

    public CategoryDto(Category category) {
        this(category.getId(), category.getCategoryCode(), category.getCategoryName());
    }
}
