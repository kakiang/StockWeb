package com.kakiang.StockWeb.service;

import com.kakiang.StockWeb.entities.Category;
import com.kakiang.StockWeb.entities.Product;
import com.kakiang.StockWeb.entities.dto.ProductDto;
import com.kakiang.StockWeb.entities.dto.ProductInputDto;
import com.kakiang.StockWeb.exceptions.DuplicateResourceException;
import com.kakiang.StockWeb.exceptions.ResourceNotFoundException;
import com.kakiang.StockWeb.repository.CategoryRepository;
import com.kakiang.StockWeb.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public List<ProductDto> getAllProducts() {
        return productRepository.findAll().stream()
                .map(ProductDto::new)
                .toList();
    }

    public List<ProductDto> getProductsByCategoryId(Long categoryId) {
        categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
        return productRepository.findAllByCategory_Id(categoryId).stream()
                .map(ProductDto::new)
                .toList();
    }

    public ProductDto getProductById(Long id) {
        var product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        return new ProductDto(product);
    }

    @Transactional
    public ProductDto createProduct(ProductInputDto productInputDto) {
        if (productRepository.existsByProductCode(productInputDto.productCode())) {
            throw new DuplicateResourceException("Product", "product_code", productInputDto.productCode());
        }
        var category = categoryRepository.findById(productInputDto.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", productInputDto.categoryId()));
        var product = new Product();
        product.setProductCode(productInputDto.productCode())
                .setProductName(productInputDto.productName())
                .setPrice(productInputDto.price())
                .setCategory(category);
        var newProduct = productRepository.save(product);
        return new ProductDto(newProduct);
    }

    @Transactional
    public List<ProductDto> createProducts(List<Product> products) {
        var newProducts = productRepository.saveAll(products);
        return newProducts.stream()
                .map(ProductDto::new)
                .toList();
    }

    @Transactional
    public ProductDto updateProduct(Long id, ProductInputDto productDetails) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("product", "id", id));

        Category newCategory = categoryRepository.findById(productDetails.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", productDetails.categoryId()));

        existingProduct.setProductCode(productDetails.productCode());
        existingProduct.setProductName(productDetails.productName());
        existingProduct.setPrice(productDetails.price());
        existingProduct.setCategory(newCategory);

        var updatedProduct = productRepository.save(existingProduct);
        return new ProductDto(updatedProduct);
    }

    @Transactional
    public boolean deleteProduct(Long id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Transactional
    public void deleteAllProducts() {
        productRepository.deleteAll();
    }
}
