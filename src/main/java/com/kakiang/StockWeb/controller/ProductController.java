package com.kakiang.StockWeb.controller;

import java.util.List;

import com.kakiang.StockWeb.entities.dto.ProductDto;
import com.kakiang.StockWeb.entities.dto.ProductInputDto;
import com.kakiang.StockWeb.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllProducts(
            @RequestParam(name = "category_id", required = false) Long categoryId) {
        var all = (categoryId != null ?
                productService.getProductsByCategoryId(categoryId) :
                productService.getAllProducts());
        return ResponseEntity.ok(all);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        return new ResponseEntity<>(
                productService.getProductById(id),
                HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<ProductDto> createProduct(
            @RequestBody @Valid ProductInputDto product) {
        return new ResponseEntity<>(
                productService.createProduct(product),
                HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable Long id, @RequestBody @Valid ProductInputDto productDetails) {
        return new ResponseEntity<>(
                productService.updateProduct(id, productDetails),
                HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        if(productService.deleteProduct(id)){
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

