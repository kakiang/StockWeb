package com.kakiang.StockWeb.service;

import com.kakiang.StockWeb.entities.Category;
import com.kakiang.StockWeb.entities.dto.CategoryDto;
import com.kakiang.StockWeb.entities.dto.CategoryWithProductsDto;
import com.kakiang.StockWeb.exceptions.AssociatedRecordsExistException;
import com.kakiang.StockWeb.exceptions.ResourceNotFoundException;
import com.kakiang.StockWeb.repository.CategoryRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryService.class);

    private final CategoryRepository categoryRepository;

    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(CategoryDto::new).toList();
    }

    public CategoryDto getCategoryById(Long id) {
        var category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        return new CategoryDto(category);
    }

    @Transactional
    public CategoryWithProductsDto getCategoryWithProducts(Long id) {
        Optional<Category> categoryOptional = categoryRepository.findCategoryWithProductsById(id);

        Category category = categoryOptional
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        return new CategoryWithProductsDto(category);
    }

    @Transactional
    public CategoryDto createCategory(Category Category) {
        var newCategory = categoryRepository.save(Category);
        return new CategoryDto(newCategory);
    }

    @Transactional
    public List<Category> createCategories(List<Category> categories) {
        return categoryRepository.saveAll(categories);
    }

    @Transactional
    public CategoryDto updateCategory(Long id, Category categoryDetails) {
        var category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("category", "id", id));
        category.setCategoryCode(categoryDetails.getCategoryCode());
        category.setCategoryName(categoryDetails.getCategoryName());

        var updatedCategory = categoryRepository.save(category);
        return new CategoryDto(updatedCategory);
    }

    @Transactional
    public void deleteCategory(Long id) {
        var cat = categoryRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Category", "id", id));
        if (!cat.getProducts().isEmpty()) {
            throw new AssociatedRecordsExistException("Impossible de supprimer cet enregistrement car il a des produits associés. Supprimez d'abord les produits associés.");
        }
        categoryRepository.deleteById(id);
    }

    @Transactional
    public void deleteCategories() {
        categoryRepository.deleteAll();
    }
}
