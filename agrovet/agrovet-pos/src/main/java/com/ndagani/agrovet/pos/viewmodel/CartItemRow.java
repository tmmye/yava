package com.ndagani.agrovet.pos.viewmodel;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.math.BigDecimal;

public class CartItemRow {

    private final IntegerProperty productId = new SimpleIntegerProperty();
    private final StringProperty productName = new SimpleStringProperty();
    private final IntegerProperty quantity = new SimpleIntegerProperty();
    private final ObjectProperty<BigDecimal> unitPrice = new SimpleObjectProperty<>(BigDecimal.ZERO);
    private final ObjectProperty<BigDecimal> lineTotal = new SimpleObjectProperty<>(BigDecimal.ZERO);
    private final IntegerProperty availableStock = new SimpleIntegerProperty();

    public CartItemRow(int productId, String productName, int quantity, BigDecimal unitPrice, int availableStock) {
        this.productId.set(productId);
        this.productName.set(productName);
        this.quantity.set(quantity);
        this.unitPrice.set(unitPrice);
        this.availableStock.set(availableStock);
        recalculateLineTotal();
    }

    public void addQuantity(int amount) {
        this.quantity.set(this.quantity.get() + amount);
        recalculateLineTotal();
    }

    public void recalculateLineTotal() {
        BigDecimal price = unitPrice.get() == null ? BigDecimal.ZERO : unitPrice.get();
        lineTotal.set(price.multiply(BigDecimal.valueOf(quantity.get())));
    }

    public int getProductId() { return productId.get(); }
    public IntegerProperty productIdProperty() { return productId; }

    public String getProductName() { return productName.get(); }
    public StringProperty productNameProperty() { return productName; }

    public int getQuantity() { return quantity.get(); }
    public IntegerProperty quantityProperty() { return quantity; }

    public BigDecimal getUnitPrice() { return unitPrice.get(); }
    public ObjectProperty<BigDecimal> unitPriceProperty() { return unitPrice; }

    public BigDecimal getLineTotal() { return lineTotal.get(); }
    public ObjectProperty<BigDecimal> lineTotalProperty() { return lineTotal; }

    public int getAvailableStock() { return availableStock.get(); }
    public IntegerProperty availableStockProperty() { return availableStock; }
}
