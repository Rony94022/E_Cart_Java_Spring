package com.gravity.ecart.entity;

public enum PaymentMethod {
    CARD("Credit / Debit Card"),
    UPI("UPI Payment"),
    NET_BANKING("Net Banking"),
    COD("Cash on Delivery");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
