package com.ndagani.agrovet.common.model;

import java.math.BigDecimal;

public class SalesReportRow {
    private int productId;
    private String productName;
    private int quantitySold;
    private BigDecimal amountEarned;

    public SalesReportRow() {
    }

    public SalesReportRow(int productId, String productName, int quantitySold, BigDecimal amountEarned) {
        this.productId = productId;
        this.productName = productName;
        this.quantitySold = quantitySold;
        this.amountEarned = amountEarned;
    }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public int getQuantitySold() { return quantitySold; }
    public void setQuantitySold(int quantitySold) { this.quantitySold = quantitySold; }

    public BigDecimal getAmountEarned() { return amountEarned; }
    public void setAmountEarned(BigDecimal amountEarned) { this.amountEarned = amountEarned; }
}
