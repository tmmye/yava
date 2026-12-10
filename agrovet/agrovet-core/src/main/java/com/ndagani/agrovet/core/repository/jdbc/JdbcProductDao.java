package com.ndagani.agrovet.core.repository.jdbc;

import com.ndagani.agrovet.common.model.Category;
import com.ndagani.agrovet.common.model.Product;
import com.ndagani.agrovet.core.config.Db;
import com.ndagani.agrovet.core.repository.ProductDao;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcProductDao implements ProductDao {

    @Override
    public Optional<Product> findById(int productId) {
        String sql = "SELECT product_id, name, category, unit_price, stock, reorder_level, unit, active, "
                + "price_updated_at, updated_at FROM products WHERE product_id = ?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find product by id", e);
        }
    }

    @Override
    public List<Product> findAll() {
        String sql = "SELECT product_id, name, category, unit_price, stock, reorder_level, unit, active, "
                + "price_updated_at, updated_at FROM products ORDER BY name";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Product> products = new ArrayList<>();
            while (rs.next()) {
                products.add(mapRow(rs));
            }
            return products;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to list products", e);
        }
    }

    @Override
    public void updatePrice(int productId, BigDecimal newPrice) {
        String sql = "UPDATE products SET unit_price = ?, price_updated_at = CURRENT_TIMESTAMP WHERE product_id = ?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, newPrice);
            ps.setInt(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update product price", e);
        }
    }

    @Override
    public void updateStock(int productId, int newStock) {
        String sql = "UPDATE products SET stock = ? WHERE product_id = ?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newStock);
            ps.setInt(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update product stock", e);
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setProductId(rs.getInt("product_id"));
        product.setName(rs.getString("name"));
        product.setCategory(Category.valueOf(rs.getString("category")));
        product.setUnitPrice(rs.getBigDecimal("unit_price"));
        product.setStock(rs.getInt("stock"));
        product.setReorderLevel(rs.getInt("reorder_level"));
        product.setUnit(rs.getString("unit"));
        product.setActive(rs.getBoolean("active"));

        Timestamp priceUpdatedAt = rs.getTimestamp("price_updated_at");
        if (priceUpdatedAt != null) {
            product.setPriceUpdatedAt(priceUpdatedAt.toLocalDateTime());
        }
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            product.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        return product;
    }
}
