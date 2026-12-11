package com.pfm.model;

public enum PaymentMethod {
    UPI("UPI"), CREDIT_CARD("Credit Card"), DEBIT_CARD("Debit Card"),
    NET_BANKING("Net Banking"), CASH("Cash"), OTHER("Other");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
