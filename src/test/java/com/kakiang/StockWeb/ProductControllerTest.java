package com.kakiang.StockWeb;

import com.kakiang.StockWeb.entities.Category;
import com.kakiang.StockWeb.entities.Product;
import com.kakiang.StockWeb.repository.CategoryRepository;
import com.kakiang.StockWeb.repository.ProductRepository;
import com.kakiang.StockWeb.service.ProductService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.shouldHaveThrown;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public class ProductControllerTest {
    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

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

    List<Long> categoryIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        productService.deleteAllProducts();
        categoryRepository.deleteAll();

        Category electronics = categoryRepository.save(new Category("Electronics", "Gadgets and devices"));
        categoryIds.add(electronics.getId());
        Category books = categoryRepository.save(new Category("Books", "All genres"));
        categoryIds.add(books.getId());

        Product laptop = new Product();
        laptop.setProductCode("LAP123")
                .setProductName("Laptop")
                .setPrice(BigDecimal.valueOf(999.99));

        Product phone = new Product();
        phone.setProductCode("PHO456")
                .setProductName("Smartphone")
                .setPrice(BigDecimal.valueOf(699.99));

        Product novel = new Product();
        novel.setProductCode("BOK789")
                .setProductName("Novel")
                .setPrice(BigDecimal.valueOf(19.99));

        laptop.setCategory(electronics);
        phone.setCategory(electronics);
        novel.setCategory(books);

        var all = productService.createProducts(List.of(laptop, phone, novel));
        all.forEach(System.out::println);
    }

    @Test
    void getAllProducts_ShouldReturnAllProducts() {
        ResponseEntity<List<Product>> response = restTemplate.exchange(
                "/api/products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(3);
    }

    @Test
    void getProductsByCategoryId_ShouldReturnProductsByCategoryId() {
        var id = categoryRepository.findAll().getFirst().getId();
        ResponseEntity<List<Product>> response = restTemplate.exchange(
                "/api/products?category_id=" + id,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(2);
    }

    @Test
    void getProductsByCategoryId_WithInvalidCategoryId_ShouldReturnNotFound() {
        ResponseEntity<Object> response = restTemplate.getForEntity("/api/products?category_id=999", Object.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void getProductById_ShouldReturnProductById() {
        var id = productService.getAllProducts().getFirst().id();
        ResponseEntity<Product> response = restTemplate.getForEntity("/api/products/" + id, Product.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void getProductById_WithInvalidId_ShouldReturnNotFound() {
        ResponseEntity<Object> response = restTemplate.getForEntity("/api/products/999", Object.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void createProduct_ShouldReturnCreatedProduct() {
        var categoryId = categoryRepository.findAll().getFirst().getId();
        var tablet = new Product("TBO01", "Tablet", BigDecimal.valueOf(899.99), categoryId);
        ResponseEntity<Product> response = restTemplate.postForEntity("/api/products", tablet, Product.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getProductCode()).isEqualTo("TBO01");
    }

    @Test
    void createProduct_WithExistingCode_ShouldReturn409Conflict() {
        var code = productService.getAllProducts().getFirst().productCode();
        var categoryId = categoryRepository.findAll().getFirst().getId();
        var tablet = new Product(code, "Tablet", BigDecimal.valueOf(899.99), categoryId);
        ResponseEntity<Object> response = restTemplate.postForEntity("/api/products", tablet, Object.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void createProduct_WithInvalidCategoryId_ShouldReturnNotFound() {
        var tablet = new Product("TBO01", "Tablet", BigDecimal.valueOf(899.99), 999L);
        ResponseEntity<Object> response = restTemplate.postForEntity("/api/products", tablet, Object.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void updateProduct_WithValidIdAndData_ShouldReturnUpdatedProduct() {
        var existingProduct = productService.getAllProducts().getFirst();
        var categories = categoryRepository.findAll();
        Long categoryId = null;

        for (var category : categories) {
            if (!Objects.equals(category.getId(), existingProduct.category().id())) {
                categoryId = category.getId();
            }
        }
        Product updatedDetails = new Product()
                .setProductCode("updated_code")
                .setProductName("updated_name")
                .setPrice(BigDecimal.valueOf(999.99))
                .setCategory(new Category().setId(categoryId));
        HttpEntity<Product> request = new HttpEntity<>(updatedDetails);

        ResponseEntity<Product> response = restTemplate.exchange(
                "/api/products/" + existingProduct.id(),
                HttpMethod.PUT,
                request,
                Product.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getProductCode()).isEqualTo("updated_code");
    }

    @Test
    void updateProduct_WithInvalidData_ShouldReturnBadRequest() {
        var existingproduct = productService.getAllProducts().getFirst();
        var categories = categoryRepository.findAll();
        Long categoryId = null;

        for (var category : categories) {
            if (!Objects.equals(category.getId(), existingproduct.category().id())) {
                categoryId = category.getId();
            }
        }
        Product updatedDetails = new Product(
                "",
                "",
                BigDecimal.valueOf(999.99),
                categoryId);
        HttpEntity<Product> request = new HttpEntity<>(updatedDetails);

        ResponseEntity<Product> response = restTemplate.exchange(
                "/api/products/" + existingproduct.id(),
                HttpMethod.PUT,
                request,
                Product.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void updateProduct_WithInvalidCategoryId_ShouldReturnNotFound() {
        var existingProduct = productService.getAllProducts().getFirst();
        Product updatedDetails = new Product(
                "updated_code",
                "updated_name",
                BigDecimal.valueOf(999.99),
                999L);
        HttpEntity<Product> request = new HttpEntity<>(updatedDetails);
        ResponseEntity<Product> response = restTemplate.exchange(
                "/api/products/" + existingProduct.id(),
                HttpMethod.PUT,
                request,
                Product.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void deleteProduct_WithValidId_ShouldReturnNoContent() {
        var idToDelete = productService.getAllProducts().getFirst().id();
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/products/" + idToDelete,
                HttpMethod.DELETE,
                null,
                Void.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        ResponseEntity<Object> response2 = restTemplate.getForEntity("/api/products/"+idToDelete, Object.class);
        assertThat(response2.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(productRepository.existsById(idToDelete)).isFalse();
    }

    @Test
    void deleteProduct_WithInValidId_ShouldReturnNotFound() {
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/products/999",
                HttpMethod.DELETE,
                null,
                Void.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
