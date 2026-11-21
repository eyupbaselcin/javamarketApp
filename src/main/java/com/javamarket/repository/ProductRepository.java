package com.javamarket.repository;

import com.javamarket.enums.ProductCategory;
import com.javamarket.model.Product;

import java.util.List;
import java.util.Optional;

/**
 * Ürün veri erişim katmanı arayüzü (Repository Pattern).
 */
public interface ProductRepository {
    List<Product> findAll();
    Optional<Product> findByCode(int code);
    Optional<Product> findByName(String name);
    List<Product> findByCategory(ProductCategory category);
    List<Product> searchByName(String keyword);
    boolean add(Product product);
    boolean removeByCode(int code);
    int count();
    void resetToDefaultCatalog();
}
