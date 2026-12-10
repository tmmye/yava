package com.ndagani.agrovet.pos.viewmodel;

import com.ndagani.agrovet.common.model.Product;
import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import java.math.BigDecimal;
import java.util.List;

public class PosViewModel {

    private final ObservableList<Product> products = FXCollections.observableArrayList();
    private final FilteredList<Product> filteredProducts = new FilteredList<>(products, p -> true);

    private final ObservableList<CartItemRow> cart = FXCollections.observableArrayList(
            item -> new Observable[]{item.quantityProperty(), item.lineTotalProperty()}
    );

    private final ObjectProperty<BigDecimal> total = new SimpleObjectProperty<>(BigDecimal.ZERO);

    public PosViewModel() {
        cart.addListener((Observable observable) -> recalculateTotal());
    }

    public void setProducts(List<Product> newProducts) {
        products.setAll(newProducts);
    }

    public void setSearchFilter(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        filteredProducts.setPredicate(product -> {
            if (q.isEmpty()) {
                return true;
            }
            String name = product.getName() == null ? "" : product.getName().toLowerCase();
            String category = product.getCategory() == null ? "" : product.getCategory().name().toLowerCase();
            return name.contains(q) || category.contains(q);
        });
    }

    public String validateQuantity(Product product, String quantityText) {
        if (product == null) {
            return "Select a product first.";
        }
        if (quantityText == null || quantityText.isBlank()) {
            return "Quantity is required.";
        }
        if (!quantityText.matches("\\d+")) {
            return "Quantity must be a positive whole number.";
        }
        int qty;
        try {
            qty = Integer.parseInt(quantityText);
        } catch (NumberFormatException e) {
            return "Quantity must be a positive whole number.";
        }
        if (qty <= 0) {
            return "Quantity must be greater than zero.";
        }

        int alreadyInCart = cart.stream()
                .filter(item -> item.getProductId() == product.getProductId())
                .mapToInt(CartItemRow::getQuantity)
                .sum();

        if (qty + alreadyInCart > product.getStock()) {
            return "Quantity exceeds available stock (" + product.getStock() + ").";
        }
        return null;
    }

    public void addToCart(Product product, int quantity) {
        for (CartItemRow item : cart) {
            if (item.getProductId() == product.getProductId()) {
                item.addQuantity(quantity);
                recalculateTotal();
                return;
            }
        }
        cart.add(new CartItemRow(
                product.getProductId(),
                product.getName(),
                quantity,
                product.getUnitPrice(),
                product.getStock()
        ));
        recalculateTotal();
    }

    public void removeFromCart(CartItemRow item) {
        cart.remove(item);
        recalculateTotal();
    }

    public void clearCart() {
        cart.clear();
        recalculateTotal();
    }

    public void recalculateTotal() {
        BigDecimal sum = BigDecimal.ZERO;
        for (CartItemRow item : cart) {
            BigDecimal line = item.getLineTotal() == null ? BigDecimal.ZERO : item.getLineTotal();
            sum = sum.add(line);
        }
        total.set(sum);
    }

    public ObservableList<Product> getProducts() {
        return products;
    }

    public FilteredList<Product> getFilteredProducts() {
        return filteredProducts;
    }

    public ObservableList<CartItemRow> getCart() {
        return cart;
    }

    public ObjectProperty<BigDecimal> totalProperty() {
        return total;
    }

    public BigDecimal getTotal() {
        return total.get();
    }

    public String getFormattedTotal() {
        BigDecimal value = getTotal() == null ? BigDecimal.ZERO : getTotal();
        return String.format("KES %.2f", value);
    }
}
