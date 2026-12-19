package com.estore.model;

public enum PaymentMethod {
    PAYPAL("Paypal"),
    PAYONEER("Payoneer"),
    CHECK("Check Payment"),
    BANK_TRANSFER("Direct Bank Transfer"),
    CASH_ON_DELIVERY("Cash on Delivery");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
