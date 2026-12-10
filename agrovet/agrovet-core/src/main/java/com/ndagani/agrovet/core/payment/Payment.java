package com.ndagani.agrovet.core.payment;

public abstract class Payment {

    public abstract Receipt process(double amount);
}
