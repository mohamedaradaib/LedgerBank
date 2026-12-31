package com.example.bankapp.model;

public enum ExpenseCategory {
    HOUSING("Housing"),
    FOOD("Food & dining"),
    TRANSPORTATION("Transportation"),
    UTILITIES("Utilities"),
    HEALTHCARE("Healthcare"),
    PAYROLL("Payroll & contractors"),
    SUPPLIES("Supplies & inventory"),
    TAXES("Taxes & fees"),
    OTHER("Other");

    private final String displayName;

    ExpenseCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
