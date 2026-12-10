package com.ndagani.agrovet.common.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class PriceUpdate implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int productId;
    private final String productName;
    private final BigDecimal newPrice;
    private final LocalDate effectiveDate;

    public PriceUpdate(int productId, String productName, BigDecimal newPrice, LocalDate effectiveDate) {
        this.productId = productId;
        this.productName = productName;
        this.newPrice = newPrice;
        this.effectiveDate = effectiveDate;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getNewPrice() {
        return newPrice;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }
}
