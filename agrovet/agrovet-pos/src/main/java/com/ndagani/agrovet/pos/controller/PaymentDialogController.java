package com.ndagani.agrovet.pos.controller;

import com.ndagani.agrovet.common.model.PaymentMethod;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PaymentDialogController {

    public record PaymentResult(PaymentMethod paymentMethod, String mpesaCode, BigDecimal amountTendered) {}

    @FXML private Label totalLabel;
    @FXML private ComboBox<PaymentMethod> paymentMethodCombo;
    @FXML private TextField amountTenderedField;
    @FXML private TextField mpesaCodeField;
    @FXML private Label messageLabel;
    @FXML private Button confirmButton;

    private BigDecimal total = BigDecimal.ZERO;
    private PaymentResult result;

    @FXML
    public void initialize() {
        paymentMethodCombo.getItems().setAll(PaymentMethod.CASH, PaymentMethod.MPESA);
        paymentMethodCombo.setValue(PaymentMethod.CASH);
        updateFieldState();

        paymentMethodCombo.valueProperty().addListener((obs, oldVal, newVal) -> updateFieldState());
    }

    public void setTotal(BigDecimal total) {
        this.total = total == null ? BigDecimal.ZERO : total;
        totalLabel.setText(String.format("Total: KES %.2f", this.total));
        if (paymentMethodCombo.getValue() == PaymentMethod.CASH && (amountTenderedField.getText() == null || amountTenderedField.getText().isBlank())) {
            amountTenderedField.setText(this.total.toPlainString());
        }
    }

    public PaymentResult getResult() {
        return result;
    }

    private void updateFieldState() {
        boolean cash = paymentMethodCombo.getValue() == PaymentMethod.CASH;
        amountTenderedField.setDisable(!cash);
        mpesaCodeField.setDisable(cash);
        if (cash) {
            mpesaCodeField.clear();
            if (amountTenderedField.getText() == null || amountTenderedField.getText().isBlank()) {
                amountTenderedField.setText(total.toPlainString());
            }
        } else {
            amountTenderedField.clear();
        }
        messageLabel.setText("");
    }

    @FXML
    private void onConfirm(ActionEvent event) {
        PaymentMethod method = paymentMethodCombo.getValue();
        if (method == null) {
            messageLabel.setText("Select a payment method.");
            return;
        }

        if (method == PaymentMethod.CASH) {
            String amountText = amountTenderedField.getText() == null ? "" : amountTenderedField.getText().trim();
            if (amountText.isEmpty()) {
                messageLabel.setText("Enter amount tendered.");
                return;
            }
            BigDecimal amount;
            try {
                amount = new BigDecimal(amountText);
            } catch (NumberFormatException e) {
                messageLabel.setText("Amount tendered must be a valid number.");
                return;
            }
            if (amount.compareTo(total) < 0) {
                messageLabel.setText("Amount tendered is less than the total.");
                return;
            }
            result = new PaymentResult(PaymentMethod.CASH, null, amount);
        } else {
            String code = mpesaCodeField.getText() == null ? "" : mpesaCodeField.getText().trim();
            if (code.isEmpty()) {
                messageLabel.setText("Enter the M-Pesa code.");
                return;
            }
            result = new PaymentResult(PaymentMethod.MPESA, code, total);
        }

        close();
    }

    @FXML
    private void onCancel(ActionEvent event) {
        result = null;
        close();
    }

    private void close() {
        Stage stage = (Stage) confirmButton.getScene().getWindow();
        stage.close();
    }
}
