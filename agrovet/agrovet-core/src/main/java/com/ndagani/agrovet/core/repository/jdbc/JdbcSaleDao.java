package com.ndagani.agrovet.core.repository.jdbc;

import com.ndagani.agrovet.common.exception.InsufficientStockException;
import com.ndagani.agrovet.common.model.Sale;
import com.ndagani.agrovet.common.model.SaleItem;
import com.ndagani.agrovet.common.model.SalesReportRow;
import com.ndagani.agrovet.core.config.Db;
import com.ndagani.agrovet.core.repository.SaleDao;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class JdbcSaleDao implements SaleDao {

    private static final String INSERT_SALE_SQL =
            "INSERT INTO sales (user_id, sale_time, payment_method, mpesa_code, total, amount_tendered, change_given, status, synced) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String REDUCE_STOCK_SQL =
            "UPDATE products SET stock = stock - ? WHERE product_id = ? AND stock >= ?";

    private static final String INSERT_SALE_ITEM_SQL =
            "INSERT INTO sale_items (sale_id, product_id, quantity, line_total, unit_price) "
                    + "VALUES (?, ?, ?, ?, ?)";

    @Override
    public List<SalesReportRow> getDailySalesReport(LocalDate date) {
        String sql = "SELECT p.product_id, p.name, "
                + "COALESCE(SUM(si.quantity), 0) AS quantity_sold, "
                + "COALESCE(SUM(si.line_total), 0) AS amount_earned "
                + "FROM products p "
                + "LEFT JOIN sale_items si ON si.product_id = p.product_id "
                + "LEFT JOIN sales s ON s.sale_id = si.sale_id AND s.status = 'COMPLETED' AND DATE(s.sale_time) = ? "
                + "GROUP BY p.product_id, p.name "
                + "ORDER BY p.name";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                List<SalesReportRow> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(new SalesReportRow(
                            rs.getInt("product_id"),
                            rs.getString("name"),
                            rs.getInt("quantity_sold"),
                            rs.getBigDecimal("amount_earned")
                    ));
                }
                return rows;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load daily sales report", e);
        }
    }

    @Override
    public double getDailyTotal(LocalDate date) {
        String sql = "SELECT COALESCE(SUM(total), 0) AS day_total FROM sales WHERE status = 'COMPLETED' AND DATE(sale_time) = ?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("day_total");
                }
                return 0.0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load daily total", e);
        }
    }

    @Override
    public Sale saveSale(Sale sale, List<SaleItem> items) {
        if (sale == null) {
            throw new IllegalArgumentException("sale is required");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("sale items are required");
        }

        Connection conn = null;
        try {
            conn = Db.getConnection();
            conn.setAutoCommit(false);

            int saleId = insertSale(conn, sale);
            sale.setSaleId(saleId);

            for (SaleItem item : items) {
                reduceStock(conn, item);
                insertSaleItem(conn, saleId, item);
            }

            conn.commit();
            return sale;
        } catch (Exception e) {
            rollbackQuietly(conn);
            if (e instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new RuntimeException("Failed to save sale", e);
        } finally {
            closeQuietly(conn);
        }
    }

    private int insertSale(Connection conn, Sale sale) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_SALE_SQL, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, sale.getUserId());
            ps.setTimestamp(2, Timestamp.valueOf(sale.getSaleTime()));
            ps.setString(3, sale.getPaymentMethod().name());
            ps.setString(4, sale.getMpesaCode());
            ps.setBigDecimal(5, sale.getTotal());
            ps.setBigDecimal(6, sale.getAmountTendered());
            ps.setBigDecimal(7, sale.getChangeGiven());
            ps.setString(8, sale.getStatus() == null ? "COMPLETED" : sale.getStatus());
            ps.setBoolean(9, sale.isSynced());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Saving sale failed: no sale_id was generated");
            }
        }
    }

    private void reduceStock(Connection conn, SaleItem item) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(REDUCE_STOCK_SQL)) {
            ps.setInt(1, item.getQuantity());
            ps.setInt(2, item.getProductId());
            ps.setInt(3, item.getQuantity());

            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new InsufficientStockException(
                        "Insufficient stock for product ID " + item.getProductId()
                                + " (requested " + item.getQuantity() + ")");
            }
        }
    }

    private void insertSaleItem(Connection conn, int saleId, SaleItem item) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_SALE_ITEM_SQL)) {
            ps.setInt(1, saleId);
            ps.setInt(2, item.getProductId());
            ps.setInt(3, item.getQuantity());
            ps.setBigDecimal(4, item.getLineTotal());
            ps.setBigDecimal(5, item.getUnitPrice());
            ps.executeUpdate();
        }
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // Original exception is more important; rollback failure is intentionally suppressed.
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {
                // Nothing useful to do when closing the connection fails.
            }
        }
    }
}
