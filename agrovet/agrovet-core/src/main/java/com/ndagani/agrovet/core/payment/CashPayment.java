package com.ndagani.agrovet.core.payment;

import com.ndagani.agrovet.common.exception.PaymentFailedException;

import java.time.LocalDateTime;

public class CashPayment extends Payment {

    private final double amountTendered;

    public CashPayment(double amountTendered) {
        this.amountTendered = amountTendered;
    }

    @Override
    public Receipt process(double amount) {
        if (amount < 0) {
            throw new PaymentFailedException("Amount cannot be negative");
        }
        if (amountTendered < amount) {
            throw new PaymentFailedException("Amount tendered is less than the total due");
        }
        double change = amountTendered - amount;
        return new Receipt("CASH", amount, amountTendered, change, null, LocalDateTime.now());
    }
}
