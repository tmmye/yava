package com.ndagani.agrovet.core.repository;

import com.ndagani.agrovet.common.model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductDao {

    Optional<Product> findById(int productId);

    List<Product> findAll();

    void insert(Product product);

    void update(Product product);

    void delete(int productId);

    void updatePrice(int productId, BigDecimal newPrice);

    void updateStock(int productId, int newStock);
}
