package com.ndagani.agrovet.core.repository;

import com.ndagani.agrovet.common.model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductDao {

    /**
     * Finds a product by its database identifier.
     *
     * @param productId the product ID
     * @return the matching product, or empty if not found
     */
    Optional<Product> findById(int productId);

    /**
     * Returns all products.
     *
     * @return a list of all product records
     */
    List<Product> findAll();

    /**
     * Inserts a new product record.
     *
     * @param product the product to insert; its generated ID is assigned back to the object
     */
    void insert(Product product);

    /**
     * Updates an existing product record.
     *
     * @param product the product with updated values (must include a valid product ID)
     */
    void update(Product product);

    /**
     * Deletes a product by its database identifier.
     *
     * @param productId the ID of the product to delete
     */
    void delete(int productId);

    /**
     * Updates the unit price of a product.
     *
     * @param productId the ID of the product to update
     * @param newPrice the new unit price
     */
    void updatePrice(int productId, BigDecimal newPrice);

    /**
     * Updates the stock quantity of a product.
     *
     * @param productId the ID of the product to update
     * @param newStock the new stock quantity
     */
    void updateStock(int productId, int newStock);
}
