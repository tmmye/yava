package com.ndagani.agrovet.core.payment;

import java.time.LocalDateTime;

public final class Receipt {

    private final String paymentMethod;
    private final double amount;
    private final double amountTendered;
    private final double change;
    private final String reference;
    private final LocalDateTime timestamp;

    public Receipt(String paymentMethod, double amount, double amountTendered,
                   double change, String reference, LocalDateTime timestamp) {
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.amountTendered = amountTendered;
        this.change = change;
        this.reference = reference;
        this.timestamp = timestamp;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public double getAmount() {
        return amount;
    }

    public double getAmountTendered() {
        return amountTendered;
    }

    public double getChange() {
        return change;
    }

    public String getReference() {
        return reference;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
