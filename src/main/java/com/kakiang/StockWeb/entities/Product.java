package com.kakiang.StockWeb.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;


@Data
@Entity
@Table(name = "products")
@Accessors(chain = true)
@NoArgsConstructor
@ToString(exclude = {"category"})
@EqualsAndHashCode(exclude = {"category"})
public class Product implements Serializable{

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonProperty("product_code")
    @Column(length=20, nullable = false, unique = true)
    private String productCode;

    @JsonProperty("product_name")
    @Column(length = 100, nullable = false)
    private String productName;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @ManyToOne
    @JoinColumn(name="category_id", nullable = false)
    @JsonBackReference
    private Category category;

}
