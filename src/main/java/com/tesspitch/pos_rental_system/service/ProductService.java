package com.tesspitch.pos_rental_system.service;

import com.tesspitch.pos_rental_system.model.Product;
import com.tesspitch.pos_rental_system.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> findAll() { return productRepository.findAll(); }

    public List<Product> findByCategory(String category) { return productRepository.findByCategoryIgnoreCase(category); }

    public List<Product> findByRentPriceRange(BigDecimal min, BigDecimal max) { return productRepository.findByRentPriceRange(min, max); }

    public Product findBySku(String sku) { return productRepository.findBySku(sku); }

    public List<String> findAllCategories() { return productRepository.findDistinctCategories(); }

    public List<Product> searchByName(String q) { return productRepository.findByNameContainingIgnoreCase(q); }
}
