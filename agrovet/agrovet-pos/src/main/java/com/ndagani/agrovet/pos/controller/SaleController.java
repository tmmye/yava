package com.ndagani.agrovet.pos.controller;

import com.ndagani.agrovet.common.model.PaymentMethod;
import com.ndagani.agrovet.common.model.Product;
import com.ndagani.agrovet.common.model.SaleItem;
import com.ndagani.agrovet.core.service.SaleService;
import com.ndagani.agrovet.pos.session.UserSession;
import com.ndagani.agrovet.pos.viewmodel.CartItemRow;
import com.ndagani.agrovet.pos.viewmodel.PosViewModel;
import javafx.beans.binding.Bindings;
import javafx.collections.transformation.FilteredList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Component
public class SaleController {

    @FXML private TextField searchField;
    @FXML private TableView<Product> productsTable;
    @FXML private TableColumn<Product, String> productNameColumn;
    @FXML private TableColumn<Product, String> productCategoryColumn;
    @FXML private TableColumn<Product, BigDecimal> productPriceColumn;
    @FXML private TableColumn<Product, Integer> productStockColumn;
    @FXML private TableColumn<Product, String> productUnitColumn;

    @FXML private TextField quantityField;
    @FXML private Button addToCartButton;
    @FXML private Label quantityMessageLabel;

    @FXML private TableView<CartItemRow> cartTable;
    @FXML private TableColumn<CartItemRow, String> cartProductColumn;
    @FXML private TableColumn<CartItemRow, Integer> cartQtyColumn;
    @FXML private TableColumn<CartItemRow, BigDecimal> cartUnitPriceColumn;
    @FXML private TableColumn<CartItemRow, BigDecimal> cartLineTotalColumn;

    @FXML private Label totalLabel;
    @FXML private Button checkoutButton;
    @FXML private Button removeItemButton;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private Label statusLabel;

    private final SaleService saleService;
    private final UserSession userSession;
    private final ConfigurableApplicationContext applicationContext;

    private final PosViewModel viewModel = new PosViewModel();

    public SaleController(SaleService saleService, UserSession userSession,
                          ConfigurableApplicationContext applicationContext) {
        this.saleService = saleService;
        this.userSession = userSession;
        this.applicationContext = applicationContext;
    }

    @FXML
    public void initialize() {
        setupProductsTable();
        setupCartTable();
        setupBindings();
        setupSearchFilter();
        setupQuantityValidation();
        loadProducts();
    }

    private void setupProductsTable() {
        productNameColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getName()));
        productCategoryColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getCategory() == null ? "" : cell.getValue().getCategory().name()));
        productPriceColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getUnitPrice()));
        productStockColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getStock()));
        productUnitColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getUnit()));

        productsTable.setItems(viewModel.getFilteredProducts());
    }

    private void setupCartTable() {
        cartProductColumn.setCellValueFactory(cell -> cell.getValue().productNameProperty());
        cartQtyColumn.setCellValueFactory(cell -> cell.getValue().quantityProperty().asObject());
        cartUnitPriceColumn.setCellValueFactory(cell -> cell.getValue().unitPriceProperty());
        cartLineTotalColumn.setCellValueFactory(cell -> cell.getValue().lineTotalProperty());

        cartTable.setItems(viewModel.getCart());
    }

    private void setupBindings() {
        totalLabel.textProperty().bind(Bindings.createStringBinding(
                viewModel::getFormattedTotal,
                viewModel.totalProperty()
        ));

        checkoutButton.disableProperty().bind(Bindings.isEmpty(viewModel.getCart()));
        removeItemButton.disableProperty().bind(cartTable.getSelectionModel().selectedItemProperty().isNull());
    }

    private void setupSearchFilter() {
        searchField.textProperty().addListener((obs, oldValue, newValue) -> viewModel.setSearchFilter(newValue));
    }

    private void setupQuantityValidation() {
        quantityField.textProperty().addListener((obs, oldValue, newValue) -> validateQuantityInput());
        productsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> validateQuantityInput());
        validateQuantityInput();
    }

    private void validateQuantityInput() {
        Product selected = productsTable.getSelectionModel().getSelectedItem();
        String qtyText = quantityField.getText();
        String error = viewModel.validateQuantity(selected, qtyText);

        boolean hasInput = qtyText != null && !qtyText.isBlank();
        boolean showInvalidBorder = hasInput && (isQuantityFormatOrRangeInvalid(qtyText, selected));
        if (showInvalidBorder) {
            if (!quantityField.getStyleClass().contains("invalid-field")) {
                quantityField.getStyleClass().add("invalid-field");
            }
        } else {
            quantityField.getStyleClass().remove("invalid-field");
        }

        if (error != null && (hasInput || selected != null)) {
            // Show useful message when user has started interacting.
            quantityMessageLabel.setText(hasInput || !qtyText.isEmpty() ? error : "");
        } else {
            quantityMessageLabel.setText("");
        }
        if (!hasInput) {
            quantityMessageLabel.setText("");
        }

        addToCartButton.setDisable(error != null);
    }

    private boolean isQuantityFormatOrRangeInvalid(String qtyText, Product selected) {
        if (!qtyText.matches("\\d+")) {
            return true;
        }
        int qty;
        try {
            qty = Integer.parseInt(qtyText);
        } catch (NumberFormatException e) {
            return true;
        }
        if (qty <= 0) {
            return true;
        }
        if (selected != null) {
            int alreadyInCart = viewModel.getCart().stream()
                    .filter(item -> item.getProductId() == selected.getProductId())
                    .mapToInt(CartItemRow::getQuantity)
                    .sum();
            return qty + alreadyInCart > selected.getStock();
        }
        return false;
    }

    private void loadProducts() {
        Task<List<Product>> task = new Task<>() {
            @Override
            protected List<Product> call() {
                return saleService.getProducts();
            }
        };

        progressIndicator.visibleProperty().bind(task.runningProperty());
        progressIndicator.managedProperty().bind(task.runningProperty());
        statusLabel.textProperty().bind(Bindings.when(task.runningProperty()).then("Loading products...").otherwise(""));

        task.setOnSucceeded(event -> {
            viewModel.setProducts(task.getValue());
            statusLabel.textProperty().unbind();
            statusLabel.setText("Products loaded.");
            progressIndicator.visibleProperty().unbind();
            progressIndicator.managedProperty().unbind();
            progressIndicator.setVisible(false);
            progressIndicator.setManaged(false);
        });

        task.setOnFailed(event -> {
            statusLabel.textProperty().unbind();
            progressIndicator.visibleProperty().unbind();
            progressIndicator.managedProperty().unbind();
            progressIndicator.setVisible(false);
            progressIndicator.setManaged(false);
            statusLabel.setText("Failed to load products.");
            showError("Failed to load products", task.getException());
        });

        Thread thread = new Thread(task, "load-products-task");
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void onAddToCart(ActionEvent event) {
        Product selected = productsTable.getSelectionModel().getSelectedItem();
        String qtyText = quantityField.getText() == null ? "" : quantityField.getText().trim();
        String error = viewModel.validateQuantity(selected, qtyText);
        if (error != null) {
            if (!quantityField.getStyleClass().contains("invalid-field")) {
                quantityField.getStyleClass().add("invalid-field");
            }
            quantityMessageLabel.setText(error);
            return;
        }

        int quantity = Integer.parseInt(qtyText);
        viewModel.addToCart(selected, quantity);
        quantityField.clear();
        quantityField.getStyleClass().remove("invalid-field");
        quantityMessageLabel.setText("");
        statusLabel.setText("Added to cart: " + selected.getName());
        validateQuantityInput();
    }

    @FXML
    private void onRemoveItem(ActionEvent event) {
        CartItemRow selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            viewModel.removeFromCart(selected);
            statusLabel.setText("Removed item from cart.");
            validateQuantityInput();
        }
    }

    @FXML
    private void onCheckout(ActionEvent event) {
        if (viewModel.getCart().isEmpty()) {
            return;
        }
        if (userSession.getCurrentUser() == null) {
            showError("Checkout failed", new IllegalStateException("No logged-in user."));
            return;
        }

        PaymentDialogController.PaymentResult paymentResult = showPaymentDialog();
        if (paymentResult == null) {
            return; // cancelled
        }

        List<SaleItem> items = new ArrayList<>();
        for (CartItemRow row : viewModel.getCart()) {
            SaleItem item = new SaleItem();
            item.setProductId(row.getProductId());
            item.setQuantity(row.getQuantity());
            item.setUnitPrice(row.getUnitPrice());
            item.setLineTotal(row.getLineTotal());
            items.add(item);
        }

        int userId = userSession.getCurrentUser().getUserId();

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                saleService.checkout(userId, items, paymentResult.paymentMethod(),
                        paymentResult.mpesaCode(), paymentResult.amountTendered());
                return null;
            }
        };

        progressIndicator.visibleProperty().bind(task.runningProperty());
        progressIndicator.managedProperty().bind(task.runningProperty());
        checkoutButton.disableProperty().unbind();
        checkoutButton.disableProperty().bind(task.runningProperty().or(Bindings.isEmpty(viewModel.getCart())));
        statusLabel.textProperty().bind(Bindings.when(task.runningProperty()).then("Processing checkout...").otherwise(""));

        task.setOnSucceeded(e -> {
            statusLabel.textProperty().unbind();
            progressIndicator.visibleProperty().unbind();
            progressIndicator.managedProperty().unbind();
            progressIndicator.setVisible(false);
            progressIndicator.setManaged(false);
            viewModel.clearCart();
            checkoutButton.disableProperty().unbind();
            checkoutButton.disableProperty().bind(Bindings.isEmpty(viewModel.getCart()));
            statusLabel.setText("Sale completed successfully.");
            showInfo("Checkout successful", "The sale was saved successfully.");
            loadProducts(); // refresh stock
        });

        task.setOnFailed(e -> {
            statusLabel.textProperty().unbind();
            progressIndicator.visibleProperty().unbind();
            progressIndicator.managedProperty().unbind();
            progressIndicator.setVisible(false);
            progressIndicator.setManaged(false);
            checkoutButton.disableProperty().unbind();
            checkoutButton.disableProperty().bind(Bindings.isEmpty(viewModel.getCart()));
            statusLabel.setText("Checkout failed.");
            showError("Checkout failed", task.getException());
        });

        Thread thread = new Thread(task, "checkout-task");
        thread.setDaemon(true);
        thread.start();
    }

    private PaymentDialogController.PaymentResult showPaymentDialog() {
        try {
            URL resource = getClass().getResource("/fxml/payment-dialog.fxml");
            if (resource == null) {
                throw new IllegalStateException("FXML not found: /fxml/payment-dialog.fxml");
            }
            FXMLLoader loader = new FXMLLoader(resource);
            loader.setControllerFactory(applicationContext::getBean);
            Parent root = loader.load();

            PaymentDialogController controller = loader.getController();
            controller.setTotal(viewModel.getTotal());

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Payment");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(checkoutButton.getScene().getWindow());
            Scene scene = new Scene(root);
            URL css = getClass().getResource("/css/pos.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }
            dialogStage.setScene(scene);
            dialogStage.showAndWait();

            return controller.getResult();
        } catch (IOException e) {
            showError("Failed to open payment dialog", e);
            return null;
        }
    }

    private void showError(String title, Throwable throwable) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        String message = throwable == null ? "Unknown error" : throwable.getMessage();
        if (message == null || message.isBlank()) {
            message = throwable.getClass().getSimpleName();
        }
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
