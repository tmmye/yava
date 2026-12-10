package com.ndagani.agrovet.core.repository;

import com.ndagani.agrovet.common.model.Sale;
import com.ndagani.agrovet.common.model.SaleItem;
import com.ndagani.agrovet.common.model.SalesReportRow;

import java.time.LocalDate;
import java.util.List;

public interface SaleDao {

    /**
     * Saves a sale and its items in one transaction.
     * Inserts the sale row, inserts every sale_item row, and reduces stock for each product.
     * Commits only if every step succeeds. Rolls back if any product has less stock than the quantity sold.
     */
    Sale saveSale(Sale sale, List<SaleItem> items);

    List<SalesReportRow> getDailySalesReport(LocalDate date);

    double getDailyTotal(LocalDate date);
}
