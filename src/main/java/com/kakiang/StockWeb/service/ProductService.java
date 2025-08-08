package com.kakiang.StockWeb.service;

import com.kakiang.StockWeb.entities.Category;
import com.kakiang.StockWeb.entities.Product;
import com.kakiang.StockWeb.entities.dto.ProductDto;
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
    public ProductDto createProduct(Product product) {
        if (productRepository.existsByProductCode(product.getProductCode())) {
            throw new DuplicateResourceException("Produit", "Code Produit", product.getProductCode());
        }
        var category = categoryRepository.findById(product.getCategory().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", product.getCategory().getId()));
        product.setCategory(category);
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
    public ProductDto updateProduct(Long id, Product productDetails) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("product", "id", id));

        Category newCategory = categoryRepository.findById(productDetails.getCategory().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", productDetails.getCategory().getId()));

        existingProduct.setProductCode(productDetails.getProductCode());
        existingProduct.setProductName(productDetails.getProductName());
        existingProduct.setPrice(productDetails.getPrice());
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
