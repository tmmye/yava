package com.ndagani.agrovet.core.payment;

import com.ndagani.agrovet.common.exception.PaymentFailedException;

import java.time.LocalDateTime;

public class MpesaPayment extends Payment {

    private final String transactionCode;

    public MpesaPayment(String transactionCode) {
        if (transactionCode == null || transactionCode.trim().length() != 10) {
            throw new PaymentFailedException("M-Pesa transaction code must be exactly 10 characters");
        }
        this.transactionCode = transactionCode.trim();
    }

    @Override
    public Receipt process(double amount) {
        if (amount < 0) {
            throw new PaymentFailedException("Amount cannot be negative");
        }
        return new Receipt("MPESA", amount, amount, 0.0, transactionCode, LocalDateTime.now());
    }
}
