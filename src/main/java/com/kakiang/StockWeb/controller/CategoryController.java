package com.kakiang.StockWeb.controller;

import java.util.List;

import com.kakiang.StockWeb.entities.Category;
import com.kakiang.StockWeb.entities.dto.CategoryDto;
import com.kakiang.StockWeb.entities.dto.CategoryWithProductsDto;
import com.kakiang.StockWeb.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<List<CategoryDto>> getAllCategories() {
        var all = categoryService.getAllCategories();
        return ResponseEntity.ok(all);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryDto> getCategoryById(@PathVariable Long id) {
        return new ResponseEntity<>(
                categoryService.getCategoryById(id),
                HttpStatus.OK);
    }

    @GetMapping("/{id}/with-products")
    public ResponseEntity<CategoryWithProductsDto> getCategoryAndProducts(@PathVariable Long id) {
        CategoryWithProductsDto categoryWithProducts = categoryService.getCategoryWithProducts(id);
        return ResponseEntity.ok(categoryWithProducts);
    }

    @PostMapping
    public ResponseEntity<CategoryDto> createCategory(@RequestBody @Valid Category category) {
        return new ResponseEntity<>(
                categoryService.createCategory(category),
                HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryDto> updateCategory(@PathVariable Long id, @Valid @RequestBody Category categoryDetails) {
        return new ResponseEntity<>(
                categoryService.updateCategory(id, categoryDetails),
                HttpStatus.OK);

//        return categoryService.updateCategory(id, categoryDetails)
//                .map(ResponseEntity::ok)
//                .orElse(ResponseEntity.badRequest().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}

