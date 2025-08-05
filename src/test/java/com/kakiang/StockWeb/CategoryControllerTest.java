package com.kakiang.StockWeb;

import com.kakiang.StockWeb.entities.Category;
import com.kakiang.StockWeb.entities.Product;
import com.kakiang.StockWeb.repository.CategoryRepository;
import com.kakiang.StockWeb.service.CategoryService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public class CategoryControllerTest {

    private static final org.slf4j.Logger log = LoggerFactory.getLogger(CategoryControllerTest.class);
    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CategoryRepository categoryRepository;

    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            "postgres:16-alpine"
    );

    @BeforeAll
    static void beforeAll() {
        postgres.start();
    }

    @AfterAll
    static void afterAll() {
        postgres.stop();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    private Long testCategoryId;
    private Long secondCategoryId;

    @BeforeEach
    void setUp() {
        categoryService.deleteCategories();
        Category testCategory = new Category("TEST", "Test Category");
        testCategoryId = categoryService.createCategory(testCategory).getId();
        Category secondCategory = new Category("SECOND", "Second Category");
        secondCategoryId = categoryService.createCategory(secondCategory).getId();
    }

    @Test
    void getAllCategories_ShouldReturnAllCategories() {
        log.info("=== Test getAllCategories_ShouldReturnAllCategories ===");
        var response = restTemplate.getForEntity("/api/categories", List.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);
    }
    @Test
    void getAllCategories_ShouldReturnAllCategoriesAndProducts() {
        var response = restTemplate.getForEntity("/api/categories/all", List.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);
    }

    @Test
    void createCategory_ShouldReturnCreatedCategory() {
        Category newCategory = new Category("NEW", "New Category");
        ResponseEntity<Category> response = restTemplate.postForEntity("/api/categories", newCategory, Category.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCategoryCode()).isEqualTo("NEW");
    }

    @Test
    void createCategory_WithInvalidData_ShouldReturnBadRequest() {
        Category invalidCategory = new Category("", "");
        ResponseEntity<Category> response = restTemplate.postForEntity("/api/categories", invalidCategory, Category.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void getCategoryById_WithValidId_ShouldReturnCategory() {
        ResponseEntity<Category> response = restTemplate.getForEntity("/api/categories/"+secondCategoryId, Category.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCategoryCode()).isEqualTo("SECOND");
    }

    @Test
    void getCategoryById_WithInvalidId_ShouldReturnNotFound() {
        long invalidId = 999L;
        ResponseEntity<Category> response = restTemplate.getForEntity("/api/categories/"+invalidId, Category.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }


    @Test
    void updateCategory_WithValidIdAndData_ShouldReturnUpdatedCategory() {
        Category updatedDetails = new Category("UPDATED", "Updated Category");
        HttpEntity<Category> request = new HttpEntity<>(updatedDetails);

        ResponseEntity<Category> response = restTemplate.exchange(
                "/api/categories/"+testCategoryId,
                HttpMethod.PUT,
                request,
                Category.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCategoryCode()).isEqualTo("UPDATED");
    }

    @Test
    void updateCategory_WithInvalidId_ShouldReturnBadRequest() {
        long invalidId = 999L;
        Category updatedDetails = new Category("UPDATED", "Updated Category");
        HttpEntity<Category> request = new HttpEntity<>(updatedDetails);

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/categories/"+invalidId,
                HttpMethod.PUT,
                request,
                String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void updateCategory_WithInvalidData_ShouldReturnBadRequest() {
        Category invalidCategory = new Category("", "");
        HttpEntity<Category> request = new HttpEntity<>(invalidCategory);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/categories/"+secondCategoryId,
                HttpMethod.PUT,
                request,
                String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void deleteCategory_WithValidId_ShouldReturnNoContent() {
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/categories/"+testCategoryId,
                HttpMethod.DELETE,
                null,
                Void.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(categoryRepository.existsById(testCategoryId)).isFalse();
    }

    @Test
    void deleteCategory_WithProducts_ShouldReturnConflictError() {
        Category newCategory = new Category("CLOTH", "Clothing");
        Product shirt = new Product();
        shirt.setProductCode("SHI001")
                .setProductName("T-Shirt")
                .setPrice(BigDecimal.valueOf(29.99));
        shirt.setCategory(newCategory);

        Set<Product> products = new HashSet<>();
        products.add(shirt);
        newCategory.setProducts(products);
        Long id = categoryRepository.save(newCategory).getId();

        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/categories/"+id,
                HttpMethod.DELETE,
                null,
                Void.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

}
