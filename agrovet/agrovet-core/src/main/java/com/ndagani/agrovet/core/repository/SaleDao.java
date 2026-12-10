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
     *
     * @param sale the sale header to persist
     * @param items the sale line items to persist
     * @return the saved sale with its generated ID set
     */
    Sale saveSale(Sale sale, List<SaleItem> items);

    /**
     * Returns a daily sales report grouped by product for the given date.
     *
     * @param date the sales date to report on
     * @return report rows containing quantity sold and amount earned per product
     */
    List<SalesReportRow> getDailySalesReport(LocalDate date);

    /**
     * Calculates the total value of completed sales for the given date.
     *
     * @param date the sales date to total
     * @return the day's completed sales total
     */
    double getDailyTotal(LocalDate date);
}
