package com.tesspitch.pos_rental_system.repository;

import com.tesspitch.pos_rental_system.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategoryIgnoreCase(String category);

    @Query("select distinct p.category from Product p where p.category is not null")
    List<String> findDistinctCategories();

    List<Product> findByNameContainingIgnoreCase(String q);

    @Query("select p from Product p where (:min is null or p.priceForRent >= :min) and (:max is null or p.priceForRent <= :max)")
    List<Product> findByRentPriceRange(@Param("min") BigDecimal min, @Param("max") BigDecimal max);

    Product findBySku(String sku);
}
