package com.ndagani.agrovet.common.model;

import java.io.Serializable;
import java.time.LocalDate;

public final class DailySalesTotal implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String branchCode;
    private final LocalDate date;
    private final double total;

    public DailySalesTotal(String branchCode, LocalDate date, double total) {
        this.branchCode = branchCode;
        this.date = date;
        this.total = total;
    }

    public String getBranchCode() {
        return branchCode;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getTotal() {
        return total;
    }
}
