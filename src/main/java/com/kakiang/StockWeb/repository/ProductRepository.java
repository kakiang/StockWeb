package com.kakiang.StockWeb.repository;

import com.kakiang.StockWeb.entities.Product;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsByProductCode(String productCode);

    @Query("SELECT DISTINCT p FROM Product p JOIN FETCH p.category WHERE p.category.id = :id")
    List<Product> findAllByCategory_Id(@Param("id")  Long categoryId);

    @Modifying
    @Query("DELETE FROM Product p WHERE p.id = :id")
    void deleteByProductId(@Param("id") Long id);
}
