package com.kakiang.StockWeb.repository;

import com.kakiang.StockWeb.entities.Category;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface CategoryRepository extends JpaRepository<Category, Long>{

    @EntityGraph(attributePaths = "products")
    Optional<Category> findCategoryWithProductsById(Long id);
}
